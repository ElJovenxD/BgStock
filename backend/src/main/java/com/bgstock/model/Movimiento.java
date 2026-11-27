package com.bgstock.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import com.bgstock.model.enums.TipoMovimiento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Document(collection = "movimientos")
@CompoundIndexes({
        @CompoundIndex(name = "idx_movimiento_producto_fecha", def = "{'productoId': 1, 'fecha': -1}"),
        @CompoundIndex(name = "idx_movimiento_tipo_fecha", def = "{'tipo': 1, 'fecha': -1}"),
        @CompoundIndex(name = "idx_movimiento_usuario_fecha", def = "{'usuarioId': 1, 'fecha': -1}"),
        @CompoundIndex(name = "idx_movimiento_proveedor_fecha", def = "{'proveedorId': 1, 'fecha': -1}")
})
public class Movimiento {

    @Id
    private ObjectId id;

    @NotNull
    private ObjectId productoId;

    @NotNull
    private ObjectId usuarioId;

    private ObjectId proveedorId;

    @NotNull
    private TipoMovimiento tipo;

    @NotNull
    @Positive
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal cantidad;

    @NotNull
    @PositiveOrZero
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal stockAnterior;

    @NotNull
    @PositiveOrZero
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal stockNuevo;

    @Size(max = 250)
    private String motivo;

    @Size(max = 100)
    private String referencia;

    @NotNull
    @PastOrPresent
    @Indexed
    private LocalDateTime fecha;

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public ObjectId getProductoId() {
        return productoId;
    }

    public void setProductoId(ObjectId productoId) {
        this.productoId = productoId;
    }

    public ObjectId getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(ObjectId usuarioId) {
        this.usuarioId = usuarioId;
    }

    public ObjectId getProveedorId() {
        return proveedorId;
    }

    public void setProveedorId(ObjectId proveedorId) {
        this.proveedorId = proveedorId;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getStockAnterior() {
        return stockAnterior;
    }

    public void setStockAnterior(BigDecimal stockAnterior) {
        this.stockAnterior = stockAnterior;
    }

    public BigDecimal getStockNuevo() {
        return stockNuevo;
    }

    public void setStockNuevo(BigDecimal stockNuevo) {
        this.stockNuevo = stockNuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
