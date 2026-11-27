package com.bgstock.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.stereotype.Service;

import com.bgstock.model.Movimiento;
import com.bgstock.model.Producto;
import com.bgstock.repository.CategoriaRepository;
import com.bgstock.repository.MovimientoRepository;
import com.bgstock.repository.ProductoRepository;
import com.bgstock.repository.ProveedorRepository;
import com.bgstock.service.dto.DashboardResponse;
import com.bgstock.service.dto.DashboardResponse.MovimientoResumen;

@Service
public class DashboardService {

    private static final String CONSULTA_STOCK_BAJO = """
            {
              "activo": true,
              "$expr": {
                "$and": [
                  { "$gt": ["$stockActual", 0] },
                  { "$lte": ["$stockActual", "$stockMinimo"] }
                ]
              }
            }
            """;

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProveedorRepository proveedorRepository;
    private final MovimientoRepository movimientoRepository;
    private final MongoTemplate mongoTemplate;

    public DashboardService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            ProveedorRepository proveedorRepository,
            MovimientoRepository movimientoRepository,
            MongoTemplate mongoTemplate) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.proveedorRepository = proveedorRepository;
        this.movimientoRepository = movimientoRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public DashboardResponse obtenerResumen() {
        long totalProductosActivos = productoRepository.countByActivoTrue();
        long productosAgotados = productoRepository
                .countByActivoTrueAndStockActualLessThanEqual(BigDecimal.ZERO);
        long productosStockBajo = mongoTemplate.count(new BasicQuery(CONSULTA_STOCK_BAJO), Producto.class);
        long totalCategoriasActivas = categoriaRepository.countByActivoTrue();
        long totalProveedoresActivos = proveedorRepository.countByActivoTrue();

        List<MovimientoResumen> movimientosRecientes = movimientoRepository.findTop10ByOrderByFechaDesc()
                .stream()
                .map(this::resumirMovimiento)
                .toList();

        return new DashboardResponse(
                totalProductosActivos,
                productosStockBajo,
                productosAgotados,
                totalCategoriasActivas,
                totalProveedoresActivos,
                movimientosRecientes);
    }

    private MovimientoResumen resumirMovimiento(Movimiento movimiento) {
        return new MovimientoResumen(
                movimiento.getId(),
                movimiento.getTipo(),
                movimiento.getCantidad(),
                movimiento.getStockAnterior(),
                movimiento.getStockNuevo(),
                movimiento.getProductoId(),
                movimiento.getUsuarioId(),
                movimiento.getProveedorId(),
                movimiento.getMotivo(),
                movimiento.getReferencia(),
                movimiento.getFecha());
    }
}
