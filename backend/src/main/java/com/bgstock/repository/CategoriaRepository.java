package com.bgstock.repository;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.bgstock.model.Categoria;

public interface CategoriaRepository extends MongoRepository<Categoria, ObjectId> {

    Optional<Categoria> findByNombreNormalizado(String nombreNormalizado);

    boolean existsByNombreNormalizado(String nombreNormalizado);

    List<Categoria> findByActivoTrueOrderByNombreAsc();

    long countByActivoTrue();
}
