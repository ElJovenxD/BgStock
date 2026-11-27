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
import com.bgstock.model.Categoria;
import com.bgstock.service.CategoriaService;
import com.bgstock.service.dto.CategoriaRequest;
import com.bgstock.service.exception.RecursoDuplicadoException;
import com.bgstock.service.exception.RecursoNoEncontradoException;

@WebMvcTest(controllers = CategoriaController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(JacksonConfig.class)
class CategoriaControllerTest {

    private static final String ID = "507f1f77bcf86cd799439011";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService categoriaService;

    @Test
    void listarRetornaCategorias() throws Exception {
        when(categoriaService.listar()).thenReturn(List.of(categoria()));

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].nombre").value("Bebidas"))
                .andExpect(jsonPath("$[0].activo").value(true));
    }

    @Test
    void obtenerPorIdRetornaCategoria() throws Exception {
        when(categoriaService.obtenerPorId(new ObjectId(ID))).thenReturn(categoria());

        mockMvc.perform(get("/api/categorias/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.nombreNormalizado").value("bebidas"));
    }

    @Test
    void crearRetorna201() throws Exception {
        when(categoriaService.registrar(any(CategoriaRequest.class))).thenReturn(categoria());

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Bebidas","descripcion":"Bebidas frias"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.nombre").value("Bebidas"));
    }

    @Test
    void actualizarRetornaCategoriaActualizada() throws Exception {
        when(categoriaService.actualizar(eq(new ObjectId(ID)), any(CategoriaRequest.class))).thenReturn(categoria());

        mockMvc.perform(put("/api/categorias/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Bebidas","descripcion":"Actualizada"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Bebidas"));
    }

    @Test
    void desactivarRetorna204() throws Exception {
        doNothing().when(categoriaService).desactivar(new ObjectId(ID));

        mockMvc.perform(delete("/api/categorias/{id}", ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void categoriaInexistenteRetorna404ConFormatoUniforme() throws Exception {
        when(categoriaService.obtenerPorId(new ObjectId(ID)))
                .thenThrow(new RecursoNoEncontradoException("Categoria no encontrada"));

        mockMvc.perform(get("/api/categorias/{id}", ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Categoria no encontrada"))
                .andExpect(jsonPath("$.path").value("/api/categorias/" + ID));
    }

    @Test
    void datosInvalidosRetornan400() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("nombre")));
    }

    @Test
    void categoriaDuplicadaRetorna409() throws Exception {
        when(categoriaService.registrar(any(CategoriaRequest.class)))
                .thenThrow(new RecursoDuplicadoException("Ya existe una categoria con ese nombre"));

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Bebidas"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Ya existe una categoria con ese nombre"));
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setId(new ObjectId(ID));
        categoria.setNombre("Bebidas");
        categoria.setNombreNormalizado("bebidas");
        categoria.setDescripcion("Bebidas frias");
        categoria.setActivo(true);
        return categoria;
    }
}
