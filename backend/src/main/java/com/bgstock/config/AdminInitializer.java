package com.bgstock.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.bgstock.model.Usuario;
import com.bgstock.model.enums.Rol;
import com.bgstock.repository.UsuarioRepository;
import com.bgstock.service.validation.ValidadorDatos;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean habilitado;
    private final String correo;
    private final String contrasena;
    private final String nombre;

    public AdminInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${security.admin.init-enabled:true}") boolean habilitado,
            @Value("${BGSTOCK_ADMIN_EMAIL:}") String correo,
            @Value("${BGSTOCK_ADMIN_PASSWORD:}") String contrasena,
            @Value("${BGSTOCK_ADMIN_NOMBRE:Administrador}") String nombre) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.habilitado = habilitado;
        this.correo = correo;
        this.contrasena = contrasena;
        this.nombre = nombre;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!habilitado) {
            return;
        }
        if (correo == null || correo.isBlank() || contrasena == null || contrasena.isBlank()) {
            log.info("Inicializacion del administrador omitida: variables BGSTOCK_ADMIN_EMAIL y BGSTOCK_ADMIN_PASSWORD no configuradas");
            return;
        }
        if (contrasena.length() < 8) {
            throw new IllegalStateException("BGSTOCK_ADMIN_PASSWORD debe tener al menos 8 caracteres");
        }

        String correoNormalizado = ValidadorDatos.correoRequerido(correo);
        if (usuarioRepository.findByCorreo(correoNormalizado).isPresent()) {
            log.info("El administrador inicial ya existe para {}", correoNormalizado);
            return;
        }

        Usuario administrador = new Usuario();
        administrador.setNombre(nombre == null || nombre.isBlank() ? "Administrador" : nombre.trim());
        administrador.setCorreo(correoNormalizado);
        administrador.setContrasenaHash(passwordEncoder.encode(contrasena));
        administrador.setRol(Rol.ADMIN);
        administrador.setActivo(true);
        usuarioRepository.save(administrador);
        log.info("Administrador inicial creado para {}", correoNormalizado);
    }
}
