package com.bgstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bgstock.model.Proveedor;
import com.bgstock.repository.ProveedorRepository;
import com.bgstock.service.dto.ProveedorRequest;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoNoEncontradoException;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProveedorService proveedorService;

    @Test
    void registrarProveedorValidoActivaYNormalizaTextos() {
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Proveedor proveedor = proveedorService.registrar(new ProveedorRequest(
                " Distribuidora Central ",
                " RFC-123 ",
                " Ana ",
                " ana@example.com ",
                " 5551234567 ",
                " Calle 1 "));

        assertEquals("Distribuidora Central", proveedor.getNombre());
        assertEquals("RFC-123", proveedor.getIdentificacionFiscal());
        assertEquals("ana@example.com", proveedor.getCorreo());
        assertTrue(proveedor.getActivo());
    }

    @Test
    void registrarProveedorConCorreoInvalidoRechazaOperacion() {
        assertThrows(OperacionInvalidaException.class, () -> proveedorService.registrar(new ProveedorRequest(
                "Proveedor",
                null,
                null,
                "correo-invalido",
                null,
                null)));

        verify(proveedorRepository, never()).save(any(Proveedor.class));
    }

    @Test
    void actualizarProveedorInexistenteRechazaOperacion() {
        ObjectId id = new ObjectId();
        when(proveedorRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> proveedorService.actualizar(id, new ProveedorRequest("Proveedor", null, null, null, null, null)));
    }

    @Test
    void desactivarProveedorAplicaBajaLogica() {
        ObjectId id = new ObjectId();
        Proveedor proveedor = new Proveedor();
        proveedor.setId(id);
        proveedor.setActivo(true);
        when(proveedorRepository.findById(id)).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        proveedorService.desactivar(id);

        assertEquals(false, proveedor.getActivo());
        verify(proveedorRepository).save(proveedor);
    }
}
