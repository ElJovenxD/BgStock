package com.bgstock.repository;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.bgstock.model.Usuario;
import com.bgstock.model.enums.Rol;

public interface UsuarioRepository extends MongoRepository<Usuario, ObjectId> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    List<Usuario> findByActivoTrueOrderByNombreAsc();

    List<Usuario> findByRolAndActivoTrueOrderByNombreAsc(Rol rol);
}
