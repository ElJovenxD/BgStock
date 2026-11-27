package com.bgstock.repository;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.bgstock.model.Proveedor;

public interface ProveedorRepository extends MongoRepository<Proveedor, ObjectId> {

    List<Proveedor> findByActivoTrueOrderByNombreAsc();

    long countByActivoTrue();
}
