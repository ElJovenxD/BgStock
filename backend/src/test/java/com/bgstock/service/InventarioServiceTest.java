package com.bgstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.transaction.annotation.Transactional;

import com.bgstock.model.Movimiento;
import com.bgstock.model.Producto;
import com.bgstock.model.Usuario;
import com.bgstock.model.enums.TipoMovimiento;
import com.bgstock.repository.MovimientoRepository;
import com.bgstock.repository.ProductoRepository;
import com.bgstock.repository.UsuarioRepository;
import com.bgstock.service.dto.RegistrarMovimientoRequest;
import com.bgstock.service.exception.ConflictoConcurrenciaException;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoInactivoException;
import com.bgstock.service.exception.RecursoNoEncontradoException;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private InventarioService inventarioService;

    private ObjectId productoId;
    private ObjectId usuarioId;
    private Producto producto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        productoId = new ObjectId();
        usuarioId = new ObjectId();
        producto = producto("10.00");
        usuario = new Usuario();
        usuario.setId(usuarioId);
        usuario.setActivo(true);
    }

    @Test
    void entradaValidaActualizaStockYRegistraMovimiento() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        stubActualizacion(producto);
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento resultado = inventarioService.registrarMovimiento(
                request(TipoMovimiento.ENTRADA, "2.50"));

        assertEquals(new BigDecimal("2.50"), resultado.getCantidad());
        assertEquals(new BigDecimal("10.00"), resultado.getStockAnterior());
        assertEquals(new BigDecimal("12.50"), resultado.getStockNuevo());
        assertEquals(TipoMovimiento.ENTRADA, resultado.getTipo());
        assertEquals(productoId, resultado.getProductoId());
        assertEquals(usuarioId, resultado.getUsuarioId());
        assertNotNull(resultado.getFecha());

        ArgumentCaptor<Movimiento> captor = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepository).save(captor.capture());
        assertEquals(new BigDecimal("12.50"), captor.getValue().getStockNuevo());
    }

    @Test
    void salidaValidaRestaStock() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        stubActualizacion(producto);
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento resultado = inventarioService.registrarMovimiento(
                request(TipoMovimiento.SALIDA, "4.00"));

        assertEquals(new BigDecimal("4.00"), resultado.getCantidad());
        assertEquals(new BigDecimal("10.00"), resultado.getStockAnterior());
        assertEquals(new BigDecimal("6.00"), resultado.getStockNuevo());
    }

    @Test
    void salidaConStockInsuficienteRechazaSinRegistrarMovimiento() {
        producto = producto("3.00");
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        stubActualizacion(null);

        assertThrows(OperacionInvalidaException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.SALIDA, "5.00")));

        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void ajusteValidoEstableceStockDestinoYCalculaDiferenciaAbsoluta() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        stubActualizacion(producto);
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento resultado = inventarioService.registrarMovimiento(
                request(TipoMovimiento.AJUSTE, "15.00"));

        assertEquals(new BigDecimal("5.00"), resultado.getCantidad());
        assertEquals(new BigDecimal("10.00"), resultado.getStockAnterior());
        assertEquals(new BigDecimal("15.00"), resultado.getStockNuevo());
    }

    @Test
    void ajusteConStockDestinoIgualAlActualRechazaSinRegistrarMovimiento() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

        assertThrows(OperacionInvalidaException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.AJUSTE, "10.00")));

        verifyNoInteractions(mongoTemplate);
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void ajusteConDestinoNegativoRechazaSinRegistrarMovimiento() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

        assertThrows(OperacionInvalidaException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.AJUSTE, "-1.00")));

        verifyNoInteractions(mongoTemplate);
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void ajusteConCambioConcurrenteRechazaSinRegistrarMovimiento() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        stubActualizacion(null);

        assertThrows(ConflictoConcurrenciaException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.AJUSTE, "15.00")));

        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void productoInexistenteRechazaOperacion() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.ENTRADA, "1.00")));

        verifyNoInteractions(usuarioRepository, mongoTemplate, movimientoRepository);
    }

    @Test
    void productoInactivoRechazaOperacion() {
        producto.setActivo(false);
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));

        assertThrows(RecursoInactivoException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.ENTRADA, "1.00")));

        verifyNoInteractions(usuarioRepository, mongoTemplate, movimientoRepository);
    }

    @Test
    void usuarioInexistenteRechazaOperacion() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.ENTRADA, "1.00")));

        verifyNoInteractions(mongoTemplate, movimientoRepository);
    }

    @Test
    void usuarioInactivoRechazaOperacion() {
        usuario.setActivo(false);
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

        assertThrows(RecursoInactivoException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.ENTRADA, "1.00")));

        verifyNoInteractions(mongoTemplate, movimientoRepository);
    }

    @Test
    void cantidadNoPositivaEnEntradaRechazaOperacion() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));

        assertThrows(OperacionInvalidaException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.ENTRADA, "0.00")));

        verifyNoInteractions(mongoTemplate);
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void falloAlGuardarMovimientoPropagaExcepcion() {
        when(productoRepository.findById(productoId)).thenReturn(Optional.of(producto));
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        stubActualizacion(producto);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenThrow(new IllegalStateException("fallo simulado al guardar movimiento"));

        assertThrows(IllegalStateException.class,
                () -> inventarioService.registrarMovimiento(request(TipoMovimiento.ENTRADA, "1.00")));

        verify(mongoTemplate).findAndModify(
                any(Query.class),
                any(UpdateDefinition.class),
                any(FindAndModifyOptions.class),
                eq(Producto.class));
    }

    @Test
    void metodoDeRegistroEstaAnotadoConTransactional() throws NoSuchMethodException {
        Transactional transactional = InventarioService.class
                .getMethod("registrarMovimiento", RegistrarMovimientoRequest.class)
                .getAnnotation(Transactional.class);

        assertNotNull(transactional);
    }

    private Producto producto(String stock) {
        Producto resultado = new Producto();
        resultado.setId(productoId);
        resultado.setActivo(true);
        resultado.setStockActual(new BigDecimal(stock));
        return resultado;
    }

    private RegistrarMovimientoRequest request(TipoMovimiento tipo, String cantidad) {
        return new RegistrarMovimientoRequest(
                productoId,
                usuarioId,
                null,
                tipo,
                new BigDecimal(cantidad),
                "motivo de prueba",
                "referencia de prueba");
    }

    private void stubActualizacion(Producto anterior) {
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(UpdateDefinition.class),
                any(FindAndModifyOptions.class),
                eq(Producto.class))).thenReturn(anterior);
    }
}
