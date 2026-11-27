package com.bgstock.security;

import org.bson.types.ObjectId;

import com.bgstock.model.Usuario;
import com.bgstock.model.enums.Rol;

public record UsuarioPrincipal(
        ObjectId id,
        String nombre,
        String correo,
        Rol rol) {

    public static UsuarioPrincipal from(Usuario usuario) {
        return new UsuarioPrincipal(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol());
    }
}
