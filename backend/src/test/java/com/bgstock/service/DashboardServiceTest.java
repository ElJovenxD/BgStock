package com.bgstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import com.bgstock.model.Movimiento;
import com.bgstock.model.Producto;
import com.bgstock.model.enums.TipoMovimiento;
import com.bgstock.repository.CategoriaRepository;
import com.bgstock.repository.MovimientoRepository;
import com.bgstock.repository.ProductoRepository;
import com.bgstock.repository.ProveedorRepository;
import com.bgstock.service.dto.DashboardResponse;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private ProveedorRepository proveedorRepository;

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void obtenerResumenUsaConteosYMovimientosReales() {
        Movimiento movimiento = new Movimiento();
        movimiento.setId(new ObjectId());
        movimiento.setProductoId(new ObjectId());
        movimiento.setUsuarioId(new ObjectId());
        movimiento.setTipo(TipoMovimiento.ENTRADA);
        movimiento.setCantidad(new BigDecimal("2.5"));
        movimiento.setStockAnterior(new BigDecimal("10.0"));
        movimiento.setStockNuevo(new BigDecimal("12.5"));
        movimiento.setFecha(LocalDateTime.of(2026, 1, 1, 10, 0));

        when(productoRepository.countByActivoTrue()).thenReturn(10L);
        when(productoRepository.countByActivoTrueAndStockActualLessThanEqual(BigDecimal.ZERO)).thenReturn(2L);
        when(mongoTemplate.count(any(Query.class), eq(Producto.class))).thenReturn(3L);
        when(categoriaRepository.countByActivoTrue()).thenReturn(4L);
        when(proveedorRepository.countByActivoTrue()).thenReturn(5L);
        when(movimientoRepository.findTop10ByOrderByFechaDesc()).thenReturn(List.of(movimiento));

        DashboardResponse respuesta = dashboardService.obtenerResumen();

        assertEquals(10L, respuesta.totalProductosActivos());
        assertEquals(3L, respuesta.productosStockBajo());
        assertEquals(2L, respuesta.productosAgotados());
        assertEquals(4L, respuesta.totalCategoriasActivas());
        assertEquals(5L, respuesta.totalProveedoresActivos());
        assertEquals(1, respuesta.movimientosRecientes().size());
        assertEquals(TipoMovimiento.ENTRADA, respuesta.movimientosRecientes().getFirst().tipo());
    }
}
