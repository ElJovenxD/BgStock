package com.bgstock.service.dto;

import java.math.BigDecimal;

import org.bson.types.ObjectId;

import com.bgstock.model.enums.TipoMovimiento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrarMovimientoRequest(
        @NotNull ObjectId productoId,
        @NotNull ObjectId usuarioId,
        ObjectId proveedorId,
        @NotNull TipoMovimiento tipo,
        @NotNull BigDecimal cantidad,
        @Size(max = 250) String motivo,
        @Size(max = 100) String referencia) {
}
