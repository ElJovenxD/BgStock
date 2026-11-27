package com.bgstock.service.dto;

import java.math.BigDecimal;

import org.bson.types.ObjectId;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 1000) String descripcion,
        @NotNull ObjectId categoriaId,
        @NotNull ObjectId proveedorId,
        @NotNull @DecimalMin("0.0") @Digits(integer = 12, fraction = 2) BigDecimal precioCompra,
        @NotNull @DecimalMin("0.0") @Digits(integer = 12, fraction = 2) BigDecimal precioVenta,
        @NotNull @PositiveOrZero BigDecimal stockMinimo,
        @NotBlank @Size(max = 30) String unidadMedida) {
}
