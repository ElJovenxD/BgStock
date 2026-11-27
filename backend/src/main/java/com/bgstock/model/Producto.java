package com.bgstock.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Document(collection = "productos")
@CompoundIndexes({
        @CompoundIndex(name = "idx_producto_categoria_activo", def = "{'categoriaId': 1, 'activo': 1}"),
        @CompoundIndex(name = "idx_producto_proveedor_activo", def = "{'proveedorId': 1, 'activo': 1}"),
        @CompoundIndex(name = "idx_producto_activo_nombre", def = "{'activo': 1, 'nombre': 1}"),
        @CompoundIndex(name = "idx_producto_activo_stock", def = "{'activo': 1, 'stockActual': 1}")
})
public class Producto {

    @Id
    private ObjectId id;

    @NotBlank
    @Size(max = 64)
    @Indexed(unique = true)
    private String sku;

    @NotBlank
    @Size(max = 150)
    private String nombre;

    @Size(max = 1000)
    private String descripcion;

    @NotNull
    private ObjectId categoriaId;

    @NotNull
    private ObjectId proveedorId;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Digits(integer = 12, fraction = 2)
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal precioCompra;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Digits(integer = 12, fraction = 2)
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal precioVenta;

    @NotNull
    @PositiveOrZero
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal stockActual;

    @NotNull
    @PositiveOrZero
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal stockMinimo;

    @NotBlank
    @Size(max = 30)
    private String unidadMedida;

    @NotNull
    private Boolean activo;

    @CreatedDate
    @PastOrPresent
    private LocalDateTime fechaCreacion;

    @LastModifiedDate
    @PastOrPresent
    private LocalDateTime fechaActualizacion;

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public ObjectId getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(ObjectId categoriaId) {
        this.categoriaId = categoriaId;
    }

    public ObjectId getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(ObjectId proveedorId) {
        this.proveedorId = proveedorId;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public BigDecimal getStockActual() {
        return stockActual;
    }

    public void setStockActual(BigDecimal stockActual) {
        this.stockActual = stockActual;
    }

    public BigDecimal getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(BigDecimal stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
