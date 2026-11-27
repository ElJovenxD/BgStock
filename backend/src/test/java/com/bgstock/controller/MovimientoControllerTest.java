package com.bgstock.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bgstock.config.JacksonConfig;
import com.bgstock.model.Movimiento;
import com.bgstock.model.enums.Rol;
import com.bgstock.model.enums.TipoMovimiento;
import com.bgstock.security.UsuarioPrincipal;
import com.bgstock.service.InventarioService;
import com.bgstock.service.dto.RegistrarMovimientoRequest;
import com.bgstock.service.exception.OperacionInvalidaException;
import com.bgstock.service.exception.RecursoNoEncontradoException;

@WebMvcTest(controllers = MovimientoController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(JacksonConfig.class)
class MovimientoControllerTest {

    private static final String MOVIMIENTO_ID = "507f1f77bcf86cd799439016";
    private static final String PRODUCTO_ID = "507f1f77bcf86cd799439017";
    private static final String USUARIO_ID = "507f1f77bcf86cd799439018";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventarioService inventarioService;

    @BeforeEach
    void autenticarOperador() {
        UsuarioPrincipal principal = new UsuarioPrincipal(
                new ObjectId(USUARIO_ID),
                "Operador",
                "operador@example.com",
                Rol.OPERATOR);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_OPERATOR"))));
    }

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listarRetornaMovimientos() throws Exception {
        when(inventarioService.listarMovimientos()).thenReturn(List.of(movimiento()));

        mockMvc.perform(get("/api/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(MOVIMIENTO_ID))
                .andExpect(jsonPath("$[0].tipo").value("ENTRADA"))
                .andExpect(jsonPath("$[0].cantidad").value(2.5));
    }

    @Test
    void registrarEntradaUsaUsuarioDelPrincipalYRetorna201() throws Exception {
        when(inventarioService.registrarMovimiento(any(RegistrarMovimientoRequest.class)))
                .thenReturn(movimiento());

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productoId":"%s",
                                  "tipo":"ENTRADA",
                                  "cantidad":2.5,
                                  "motivo":"Compra",
                                  "referencia":"FAC-1"
                                }
                                """.formatted(PRODUCTO_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(MOVIMIENTO_ID))
                .andExpect(jsonPath("$.stockNuevo").value(12.5));

        ArgumentCaptor<RegistrarMovimientoRequest> captor = ArgumentCaptor.forClass(RegistrarMovimientoRequest.class);
        verify(inventarioService).registrarMovimiento(captor.capture());
        assertEquals(USUARIO_ID, captor.getValue().usuarioId().toHexString());
    }

    @Test
    void stockInsuficienteRetorna400() throws Exception {
        when(inventarioService.registrarMovimiento(any(RegistrarMovimientoRequest.class)))
                .thenThrow(new OperacionInvalidaException("Stock insuficiente para realizar la salida"));

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movimientoJson("SALIDA", "99")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Stock insuficiente para realizar la salida"));
    }

    @Test
    void productoInexistenteRetorna404() throws Exception {
        when(inventarioService.registrarMovimiento(any(RegistrarMovimientoRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Producto no encontrado"));

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(movimientoJson("ENTRADA", "1")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private Movimiento movimiento() {
        Movimiento movimiento = new Movimiento();
        movimiento.setId(new ObjectId(MOVIMIENTO_ID));
        movimiento.setProductoId(new ObjectId(PRODUCTO_ID));
        movimiento.setUsuarioId(new ObjectId(USUARIO_ID));
        movimiento.setTipo(TipoMovimiento.ENTRADA);
        movimiento.setCantidad(new BigDecimal("2.5"));
        movimiento.setStockAnterior(new BigDecimal("10.0"));
        movimiento.setStockNuevo(new BigDecimal("12.5"));
        movimiento.setMotivo("Compra");
        movimiento.setReferencia("FAC-1");
        movimiento.setFecha(LocalDateTime.of(2026, 1, 1, 10, 0));
        return movimiento;
    }

    private String movimientoJson(String tipo, String cantidad) {
        return """
                {
                  "productoId":"%s",
                  "tipo":"%s",
                  "cantidad":%s,
                  "motivo":"Compra",
                  "referencia":"FAC-1"
                }
                """.formatted(PRODUCTO_ID, tipo, cantidad);
    }
}
