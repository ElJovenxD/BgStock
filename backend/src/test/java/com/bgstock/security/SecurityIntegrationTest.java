package com.bgstock.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bgstock.model.Categoria;
import com.bgstock.model.Movimiento;
import com.bgstock.model.Usuario;
import com.bgstock.model.enums.Rol;
import com.bgstock.model.enums.TipoMovimiento;
import com.bgstock.repository.UsuarioRepository;
import com.bgstock.service.CategoriaService;
import com.bgstock.service.InventarioService;
import com.bgstock.service.ProductoService;
import com.bgstock.service.UsuarioService;
import com.bgstock.service.dto.RegistrarMovimientoRequest;

@SpringBootTest(properties = {
        "spring.mongodb.uri=mongodb://localhost:27017/bgstock_test",
        "security.jwt.secret=test-secret-key-for-bgstock-tests-1234567890",
        "security.admin.init-enabled=false"
})
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    private static final String ADMIN_ID = "507f1f77bcf86cd799439021";
    private static final String OPERATOR_ID = "507f1f77bcf86cd799439022";
    private static final String PRODUCTO_ID = "507f1f77bcf86cd799439023";
    private static final String USUARIO_FALSO_ID = "507f1f77bcf86cd799439099";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

    @MockitoBean
    private InventarioService inventarioService;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private UsuarioService usuarioService;

    private Usuario administrador;
    private Usuario operador;

    @BeforeEach
    void setUp() {
        administrador = usuario(ADMIN_ID, "Administrador", "admin@example.com", Rol.ADMIN, "Admin1234");
        operador = usuario(OPERATOR_ID, "Operador", "operador@example.com", Rol.OPERATOR, "Oper1234");
    }

    @Test
    void loginCorrectoRetornaToken() throws Exception {
        when(usuarioRepository.findByCorreo("admin@example.com")).thenReturn(Optional.of(administrador));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"admin@example.com","contrasena":"Admin1234"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.usuario.correo").value("admin@example.com"))
                .andExpect(jsonPath("$.usuario.contrasenaHash").doesNotExist());
    }

    @Test
    void contrasenaIncorrectaRetorna401Generico() throws Exception {
        when(usuarioRepository.findByCorreo("admin@example.com")).thenReturn(Optional.of(administrador));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"admin@example.com","contrasena":"incorrecta"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales invalidas"));
    }

    @Test
    void usuarioInexistenteRetorna401Generico() throws Exception {
        when(usuarioRepository.findByCorreo("nadie@example.com")).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"nadie@example.com","contrasena":"Cualquiera1"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales invalidas"));
    }

    @Test
    void usuarioInactivoRetorna401Generico() throws Exception {
        administrador.setActivo(false);
        when(usuarioRepository.findByCorreo("admin@example.com")).thenReturn(Optional.of(administrador));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"admin@example.com","contrasena":"Admin1234"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales invalidas"));
    }

    @Test
    void tokenValidoPermiteConsultarMeSinContrasenaHash() throws Exception {
        autenticarUsuario(administrador);
        when(usuarioRepository.findById(administrador.getId())).thenReturn(Optional.of(administrador));

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(administrador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("admin@example.com"))
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.contrasenaHash").doesNotExist());
    }

    @Test
    void tokenExpiradoRetorna401() throws Exception {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(administrador.getCorreo())
                .issuedAt(ahora.minusSeconds(7200))
                .expiresAt(ahora.minusSeconds(3600))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims)).getTokenValue();

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoRetorna401() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token.invalido.firmado"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endpointProtegidoSinTokenRetorna401() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Autenticacion requerida o token invalido"));
    }

    @Test
    void adminPuedeCrearCategoria() throws Exception {
        autenticarUsuario(administrador);
        when(categoriaService.registrar(any())).thenReturn(categoria());

        mockMvc.perform(post("/api/categorias")
                        .header(HttpHeaders.AUTHORIZATION, bearer(administrador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Bebidas"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Bebidas"));
    }

    @Test
    void operadorPuedeConsultarProductos() throws Exception {
        autenticarUsuario(operador);
        when(productoService.listar()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos")
                        .header(HttpHeaders.AUTHORIZATION, bearer(operador)))
                .andExpect(status().isOk());
    }

    @Test
    void operadorNoPuedeCrearCategoria() throws Exception {
        autenticarUsuario(operador);

        mockMvc.perform(post("/api/categorias")
                        .header(HttpHeaders.AUTHORIZATION, bearer(operador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Bebidas"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("No tiene permisos para realizar esta operacion"));
    }

    @Test
    void operadorNoPuedeGestionarUsuarios() throws Exception {
        autenticarUsuario(operador);

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, bearer(operador)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeGestionarUsuarios() throws Exception {
        autenticarUsuario(administrador);
        when(usuarioService.listar()).thenReturn(List.of());

        mockMvc.perform(get("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, bearer(administrador)))
                .andExpect(status().isOk());
    }

    @Test
    void adminPuedeCrearOperador() throws Exception {
        autenticarUsuario(administrador);
        when(usuarioService.crearOperador(any())).thenReturn(new com.bgstock.service.dto.UsuarioResponse(
                new ObjectId(OPERATOR_ID),
                "Operador",
                "operador@example.com",
                Rol.OPERATOR,
                true,
                null,
                null,
                null));

        mockMvc.perform(post("/api/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, bearer(administrador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre":"Operador",
                                  "correo":"operador@example.com",
                                  "contrasena":"Oper1234"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("OPERATOR"));
    }

    @Test
    void movimientoIgnoraUsuarioIdFalsificadoYUsaElDelToken() throws Exception {
        autenticarUsuario(operador);
        when(inventarioService.registrarMovimiento(any(RegistrarMovimientoRequest.class)))
                .thenReturn(movimiento());

        mockMvc.perform(post("/api/movimientos")
                        .header(HttpHeaders.AUTHORIZATION, bearer(operador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productoId":"%s",
                                  "usuarioId":"%s",
                                  "tipo":"ENTRADA",
                                  "cantidad":2.5,
                                  "motivo":"Compra",
                                  "referencia":"FAC-1"
                                }
                                """.formatted(PRODUCTO_ID, USUARIO_FALSO_ID)))
                .andExpect(status().isCreated());

        ArgumentCaptor<RegistrarMovimientoRequest> captor = ArgumentCaptor.forClass(RegistrarMovimientoRequest.class);
        verify(inventarioService).registrarMovimiento(captor.capture());
        assertEquals(OPERATOR_ID, captor.getValue().usuarioId().toHexString());
    }

    private void autenticarUsuario(Usuario usuario) {
        when(usuarioRepository.findByCorreo(usuario.getCorreo())).thenReturn(Optional.of(usuario));
    }

    private String bearer(Usuario usuario) {
        return "Bearer " + jwtService.generarToken(usuario);
    }

    private Usuario usuario(String id, String nombre, String correo, Rol rol, String contrasena) {
        Usuario usuario = new Usuario();
        usuario.setId(new ObjectId(id));
        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setRol(rol);
        usuario.setActivo(true);
        usuario.setContrasenaHash(passwordEncoder.encode(contrasena));
        return usuario;
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setId(new ObjectId("507f1f77bcf86cd799439024"));
        categoria.setNombre("Bebidas");
        categoria.setNombreNormalizado("bebidas");
        categoria.setActivo(true);
        return categoria;
    }

    private Movimiento movimiento() {
        Movimiento movimiento = new Movimiento();
        movimiento.setId(new ObjectId("507f1f77bcf86cd799439025"));
        movimiento.setProductoId(new ObjectId(PRODUCTO_ID));
        movimiento.setUsuarioId(operador.getId());
        movimiento.setTipo(TipoMovimiento.ENTRADA);
        movimiento.setCantidad(new BigDecimal("2.5"));
        movimiento.setStockAnterior(new BigDecimal("10.0"));
        movimiento.setStockNuevo(new BigDecimal("12.5"));
        movimiento.setFecha(LocalDateTime.of(2026, 1, 1, 10, 0));
        return movimiento;
    }
}
