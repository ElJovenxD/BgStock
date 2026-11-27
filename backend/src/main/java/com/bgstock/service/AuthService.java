package com.bgstock.service;

import java.time.LocalDateTime;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bgstock.model.Usuario;
import com.bgstock.repository.UsuarioRepository;
import com.bgstock.security.JwtService;
import com.bgstock.security.UsuarioPrincipal;
import com.bgstock.service.dto.LoginRequest;
import com.bgstock.service.dto.LoginResponse;
import com.bgstock.service.dto.UsuarioResponse;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.validation.ValidadorDatos;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        ValidadorDatos.requerido(request, "solicitud");
        String correo = ValidadorDatos.correoRequerido(request.correo());
        String contrasena = validarContrasena(request.contrasena());

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(this::credencialesInvalidas);
        if (!Boolean.TRUE.equals(usuario.getActivo())
                || usuario.getContrasenaHash() == null
                || !passwordEncoder.matches(contrasena, usuario.getContrasenaHash())) {
            throw credencialesInvalidas();
        }

        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        String token = jwtService.generarToken(usuario);
        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpiracionSegundos(),
                UsuarioResponse.from(usuario));
    }

    public UsuarioResponse obtenerUsuarioActual(UsuarioPrincipal principal) {
        if (principal == null || principal.id() == null) {
            throw credencialesInvalidas();
        }
        Usuario usuario = usuarioRepository.findById(principal.id())
                .filter(actual -> Boolean.TRUE.equals(actual.getActivo()))
                .orElseThrow(this::credencialesInvalidas);
        return UsuarioResponse.from(usuario);
    }

    private String validarContrasena(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new OperacionInvalidaException("contrasena es obligatoria");
        }
        if (valor.length() > 100) {
            throw new OperacionInvalidaException("contrasena no puede superar 100 caracteres");
        }
        return valor;
    }

    private BadCredentialsException credencialesInvalidas() {
        return new BadCredentialsException("Credenciales invalidas");
    }
}
