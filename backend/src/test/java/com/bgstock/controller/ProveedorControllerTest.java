package com.bgstock.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bgstock.config.JacksonConfig;
import com.bgstock.model.Proveedor;
import com.bgstock.service.ProveedorService;
import com.bgstock.service.dto.ProveedorRequest;

@WebMvcTest(controllers = ProveedorController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(JacksonConfig.class)
class ProveedorControllerTest {

    private static final String ID = "507f1f77bcf86cd799439012";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProveedorService proveedorService;

    @Test
    void listarRetornaProveedores() throws Exception {
        when(proveedorService.listar()).thenReturn(List.of(proveedor()));

        mockMvc.perform(get("/api/proveedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].nombre").value("Distribuidora"));
    }

    @Test
    void crearRetorna201() throws Exception {
        when(proveedorService.registrar(any(ProveedorRequest.class))).thenReturn(proveedor());

        mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre":"Distribuidora",
                                  "identificacionFiscal":"RFC-1",
                                  "contacto":"Ana",
                                  "correo":"ana@example.com",
                                  "telefono":"5551234567",
                                  "direccion":"Calle 1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void actualizarRetorna200() throws Exception {
        when(proveedorService.actualizar(eq(new ObjectId(ID)), any(ProveedorRequest.class)))
                .thenReturn(proveedor());

        mockMvc.perform(put("/api/proveedores/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Distribuidora Actualizada"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Distribuidora"));
    }

    @Test
    void desactivarRetorna204() throws Exception {
        doNothing().when(proveedorService).desactivar(new ObjectId(ID));

        mockMvc.perform(delete("/api/proveedores/{id}", ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void correoInvalidoRetorna400() throws Exception {
        mockMvc.perform(post("/api/proveedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Distribuidora","correo":"correo-invalido"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private Proveedor proveedor() {
        Proveedor proveedor = new Proveedor();
        proveedor.setId(new ObjectId(ID));
        proveedor.setNombre("Distribuidora");
        proveedor.setCorreo("ana@example.com");
        proveedor.setActivo(true);
        return proveedor;
    }
}
