package com.bgstock.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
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
import com.bgstock.service.validation.ValidadorDatos;

@Service
public class InventarioService {

    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final MongoTemplate mongoTemplate;

    public InventarioService(
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository,
            MovimientoRepository movimientoRepository,
            MongoTemplate mongoTemplate) {
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.movimientoRepository = movimientoRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Transactional
    public Movimiento registrarMovimiento(RegistrarMovimientoRequest request) {
        validarRequest(request);
        Producto producto = obtenerProductoActivo(request.productoId());
        Usuario usuario = obtenerUsuarioActivo(request.usuarioId());

        Movimiento movimiento = new Movimiento();
        movimiento.setProductoId(producto.getId());
        movimiento.setUsuarioId(usuario.getId());
        movimiento.setProveedorId(request.proveedorId());
        movimiento.setTipo(request.tipo());
        movimiento.setMotivo(ValidadorDatos.textoOpcional(request.motivo(), "motivo", 250));
        movimiento.setReferencia(ValidadorDatos.textoOpcional(request.referencia(), "referencia", 100));
        movimiento.setFecha(LocalDateTime.now());

        switch (request.tipo()) {
            case ENTRADA -> aplicarEntrada(producto.getId(), request.cantidad(), movimiento);
            case SALIDA -> aplicarSalida(producto.getId(), request.cantidad(), movimiento);
            case AJUSTE -> aplicarAjuste(producto, request.cantidad(), movimiento);
        }

        return movimientoRepository.save(movimiento);
    }

    public List<Movimiento> listarMovimientos() {
        return movimientoRepository.findAllByOrderByFechaDesc();
    }

    private void aplicarEntrada(ObjectId productoId, BigDecimal cantidad, Movimiento movimiento) {
        BigDecimal cantidadEntrada = ValidadorDatos.decimalPositivo(cantidad, "cantidad");
        Query query = Query.query(Criteria.where("_id").is(productoId).and("activo").is(true));
        Producto anterior = ejecutarActualizacion(query, new Update().inc("stockActual", cantidadEntrada));
        if (anterior == null) {
            throw new ConflictoConcurrenciaException("El producto fue modificado concurrentemente");
        }

        BigDecimal stockAnterior = obtenerStock(anterior);
        movimiento.setCantidad(cantidadEntrada);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockNuevo(stockAnterior.add(cantidadEntrada));
    }

    private void aplicarSalida(ObjectId productoId, BigDecimal cantidad, Movimiento movimiento) {
        BigDecimal cantidadSalida = ValidadorDatos.decimalPositivo(cantidad, "cantidad");
        Query query = Query.query(Criteria.where("_id").is(productoId)
                .and("activo").is(true)
                .and("stockActual").gte(cantidadSalida));
        Producto anterior = ejecutarActualizacion(query, new Update().inc("stockActual", cantidadSalida.negate()));
        if (anterior == null) {
            throw new OperacionInvalidaException("Stock insuficiente para realizar la salida");
        }

        BigDecimal stockAnterior = obtenerStock(anterior);
        movimiento.setCantidad(cantidadSalida);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockNuevo(stockAnterior.subtract(cantidadSalida));
    }

    private void aplicarAjuste(Producto producto, BigDecimal stockDestino, Movimiento movimiento) {
        BigDecimal destino = ValidadorDatos.decimalNoNegativo(stockDestino, "cantidad");
        BigDecimal stockEsperado = obtenerStock(producto);
        if (destino.compareTo(stockEsperado) == 0) {
            throw new OperacionInvalidaException("El stock destino debe ser diferente al stock actual");
        }

        Query query = Query.query(Criteria.where("_id").is(producto.getId())
                .and("activo").is(true)
                .and("stockActual").is(stockEsperado));
        Producto anterior = ejecutarActualizacion(query, new Update().set("stockActual", destino));
        if (anterior == null) {
            throw new ConflictoConcurrenciaException("El stock del producto cambio durante el ajuste");
        }

        BigDecimal stockAnterior = obtenerStock(anterior);
        movimiento.setCantidad(destino.subtract(stockAnterior).abs());
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockNuevo(destino);
    }

    private Producto ejecutarActualizacion(Query query, Update update) {
        return mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(false),
                Producto.class);
    }

    private BigDecimal obtenerStock(Producto producto) {
        if (producto.getStockActual() == null) {
            throw new ConflictoConcurrenciaException("El producto no tiene stockActual definido");
        }
        return producto.getStockActual();
    }

    private void validarRequest(RegistrarMovimientoRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        ValidadorDatos.requerido(request.productoId(), "productoId");
        ValidadorDatos.requerido(request.usuarioId(), "usuarioId");
        ValidadorDatos.requerido(request.tipo(), "tipo");
        ValidadorDatos.requerido(request.cantidad(), "cantidad");
    }

    private Producto obtenerProductoActivo(ObjectId productoId) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new RecursoInactivoException("El producto no esta activo");
        }
        return producto;
    }

    private Usuario obtenerUsuarioActivo(ObjectId usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new RecursoInactivoException("El usuario no esta activo");
        }
        return usuario;
    }
}
