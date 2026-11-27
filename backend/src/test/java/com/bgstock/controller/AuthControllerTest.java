package com.bgstock.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bgstock.config.JacksonConfig;
import com.bgstock.model.enums.Rol;
import com.bgstock.security.UsuarioPrincipal;
import com.bgstock.service.AuthService;
import com.bgstock.service.dto.LoginRequest;
import com.bgstock.service.dto.LoginResponse;
import com.bgstock.service.dto.UsuarioResponse;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(JacksonConfig.class)
class AuthControllerTest {

    private static final String USUARIO_ID = "507f1f77bcf86cd799439011";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginCorrectoRetornaTokenSinContrasenaHash() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"admin@example.com","contrasena":"secreto123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-de-prueba"))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiraEnSegundos").value(3600))
                .andExpect(jsonPath("$.usuario.correo").value("admin@example.com"))
                .andExpect(jsonPath("$.usuario.contrasenaHash").doesNotExist());
    }

    @Test
    void credencialesInvalidasRetornan401() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Credenciales invalidas"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"admin@example.com","contrasena":"incorrecta"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Credenciales invalidas"));
    }

    @Test
    void meRetornaUsuarioAutenticadoSinContrasenaHash() throws Exception {
        UsuarioPrincipal principal = new UsuarioPrincipal(
                new ObjectId(USUARIO_ID),
                "Administrador",
                "admin@example.com",
                Rol.ADMIN);
        when(authService.obtenerUsuarioActual(any(UsuarioPrincipal.class)))
                .thenReturn(usuarioResponse());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("admin@example.com"))
                .andExpect(jsonPath("$.contrasenaHash").doesNotExist());
    }

    private LoginResponse loginResponse() {
        return new LoginResponse("token-de-prueba", "Bearer", 3600, usuarioResponse());
    }

    private UsuarioResponse usuarioResponse() {
        return new UsuarioResponse(
                new ObjectId(USUARIO_ID),
                "Administrador",
                "admin@example.com",
                Rol.ADMIN,
                true,
                null,
                null,
                null);
    }
}
