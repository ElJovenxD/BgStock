package com.bgstock.service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.bson.types.ObjectId;

import com.bgstock.model.enums.TipoMovimiento;

public record DashboardResponse(
        long totalProductosActivos,
        long productosStockBajo,
        long productosAgotados,
        long totalCategoriasActivas,
        long totalProveedoresActivos,
        List<MovimientoResumen> movimientosRecientes) {

    public record MovimientoResumen(
            ObjectId id,
            TipoMovimiento tipo,
            BigDecimal cantidad,
            BigDecimal stockAnterior,
            BigDecimal stockNuevo,
            ObjectId productoId,
            ObjectId usuarioId,
            ObjectId proveedorId,
            String motivo,
            String referencia,
            LocalDateTime fecha) {
    }
}
