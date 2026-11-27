package com.bgstock.service.dto;

import java.time.LocalDateTime;

import org.bson.types.ObjectId;

import com.bgstock.model.Usuario;
import com.bgstock.model.enums.Rol;

public record UsuarioResponse(
        ObjectId id,
        String nombre,
        String correo,
        Rol rol,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion,
        LocalDateTime ultimoAcceso) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.getActivo(),
                usuario.getFechaCreacion(),
                usuario.getFechaActualizacion(),
                usuario.getUltimoAcceso());
    }
}
