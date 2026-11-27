package com.bgstock.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.bgstock.model.Producto;

public interface ProductoRepository extends MongoRepository<Producto, ObjectId> {

    Optional<Producto> findBySku(String sku);

    boolean existsBySku(String sku);

    List<Producto> findByCategoriaIdAndActivoTrueOrderByNombreAsc(ObjectId categoriaId);

    List<Producto> findByProveedorIdAndActivoTrueOrderByNombreAsc(ObjectId proveedorId);

    List<Producto> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    List<Producto> findByActivoTrueAndStockActualLessThanEqualOrderByStockActualAsc(BigDecimal stockActual);

    List<Producto> findByActivoTrueOrderByNombreAsc();

    long countByActivoTrue();

    long countByActivoTrueAndStockActualLessThanEqual(BigDecimal stockActual);
}
