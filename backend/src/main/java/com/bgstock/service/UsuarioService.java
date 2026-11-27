package com.bgstock.service;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bgstock.model.Usuario;
import com.bgstock.model.enums.Rol;
import com.bgstock.repository.UsuarioRepository;
import com.bgstock.service.dto.CrearOperadorRequest;
import com.bgstock.service.dto.UsuarioResponse;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoDuplicadoException;
import com.bgstock.service.exception.RecursoNoEncontradoException;
import com.bgstock.service.validation.ValidadorDatos;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    public UsuarioResponse crearOperador(CrearOperadorRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        String nombre = ValidadorDatos.textoRequerido(request.nombre(), "nombre", 100);
        String correo = ValidadorDatos.correoRequerido(request.correo());
        String contrasena = validarContrasena(request.contrasena());

        if (usuarioRepository.findByCorreo(correo).isPresent()) {
            throw new RecursoDuplicadoException("Ya existe un usuario con ese correo");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setContrasenaHash(passwordEncoder.encode(contrasena));
        usuario.setRol(Rol.OPERATOR);
        usuario.setActivo(true);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public void desactivar(ObjectId id) {
        if (id == null) {
            throw new OperacionInvalidaException("El id del usuario es obligatorio");
        }
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (usuario.getRol() == Rol.ADMIN) {
            throw new OperacionInvalidaException("No se puede desactivar a un administrador mediante este endpoint");
        }
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    private String validarContrasena(String valor) {
        if (valor == null || valor.length() < 8 || valor.length() > 100) {
            throw new OperacionInvalidaException("contrasena debe tener entre 8 y 100 caracteres");
        }
        return valor;
    }
}
