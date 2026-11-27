package com.bgstock.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bgstock.model.Usuario;
import com.bgstock.model.enums.Rol;
import com.bgstock.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AdminInitializerTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void creaAdministradorInicialConVariablesDeEntorno() {
        when(usuarioRepository.findByCorreo("admin@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Secreta123")).thenReturn("hash-bcrypt");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AdminInitializer initializer = new AdminInitializer(
                usuarioRepository,
                passwordEncoder,
                true,
                " ADMIN@Example.com ",
                "Secreta123",
                " Jefe ");

        initializer.run(null);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        Usuario administrador = captor.getValue();
        assertEquals("admin@example.com", administrador.getCorreo());
        assertEquals("Jefe", administrador.getNombre());
        assertEquals("hash-bcrypt", administrador.getContrasenaHash());
        assertEquals(Rol.ADMIN, administrador.getRol());
        assertTrue(administrador.getActivo());
    }

    @Test
    void noCreaAdministradorSiFaltanVariables() {
        AdminInitializer initializer = new AdminInitializer(
                usuarioRepository,
                passwordEncoder,
                true,
                "",
                "",
                "Administrador");

        initializer.run(null);

        verifyNoInteractions(usuarioRepository, passwordEncoder);
    }

    @Test
    void rechazaContrasenaInicialDemasiadoCorta() {
        AdminInitializer initializer = new AdminInitializer(
                usuarioRepository,
                passwordEncoder,
                true,
                "admin@example.com",
                "corta",
                "Administrador");

        assertThrows(IllegalStateException.class, () -> initializer.run(null));
        verifyNoInteractions(usuarioRepository, passwordEncoder);
    }
}
