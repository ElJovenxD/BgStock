package com.bgstock.repository;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.bgstock.model.Movimiento;
import com.bgstock.model.enums.TipoMovimiento;

public interface MovimientoRepository extends MongoRepository<Movimiento, ObjectId> {

    List<Movimiento> findByProductoIdOrderByFechaDesc(ObjectId productoId);

    List<Movimiento> findByTipoOrderByFechaDesc(TipoMovimiento tipo);

    List<Movimiento> findByUsuarioIdOrderByFechaDesc(ObjectId usuarioId);

    List<Movimiento> findByProveedorIdOrderByFechaDesc(ObjectId proveedorId);

    List<Movimiento> findAllByOrderByFechaDesc();

    List<Movimiento> findTop10ByOrderByFechaDesc();
}
