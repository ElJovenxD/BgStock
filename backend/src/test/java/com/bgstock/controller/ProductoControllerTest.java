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

import java.math.BigDecimal;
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
import com.bgstock.model.Producto;
import com.bgstock.service.ProductoService;
import com.bgstock.service.dto.ProductoRequest;

@WebMvcTest(controllers = ProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(JacksonConfig.class)
class ProductoControllerTest {

    private static final String ID = "507f1f77bcf86cd799439013";
    private static final String CATEGORIA_ID = "507f1f77bcf86cd799439014";
    private static final String PROVEEDOR_ID = "507f1f77bcf86cd799439015";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    @Test
    void listarRetornaProductos() throws Exception {
        when(productoService.listar()).thenReturn(List.of(producto()));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ID))
                .andExpect(jsonPath("$[0].sku").value("SKU-001"))
                .andExpect(jsonPath("$[0].stockActual").value(10.5));
    }

    @Test
    void obtenerPorIdRetornaProducto() throws Exception {
        when(productoService.obtenerPorId(new ObjectId(ID))).thenReturn(producto());

        mockMvc.perform(get("/api/productos/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-001"));
    }

    @Test
    void buscarPorNombreRetornaProductos() throws Exception {
        when(productoService.buscarPorNombre("cafe")).thenReturn(List.of(producto()));

        mockMvc.perform(get("/api/productos/buscar").param("nombre", "cafe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Cafe"));
    }

    @Test
    void buscarPorSkuRetornaProducto() throws Exception {
        when(productoService.buscarPorSku("SKU-001")).thenReturn(producto());

        mockMvc.perform(get("/api/productos/sku/{sku}", "SKU-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-001"));
    }

    @Test
    void crearRetorna201() throws Exception {
        when(productoService.registrar(any(ProductoRequest.class))).thenReturn(producto());

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID));
    }

    @Test
    void actualizarRetorna200SinModificarStock() throws Exception {
        when(productoService.actualizar(eq(new ObjectId(ID)), any(ProductoRequest.class)))
                .thenReturn(producto());

        mockMvc.perform(put("/api/productos/{id}", ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockActual").value(10.5));
    }

    @Test
    void desactivarRetorna204() throws Exception {
        doNothing().when(productoService).desactivar(new ObjectId(ID));

        mockMvc.perform(delete("/api/productos/{id}", ID))
                .andExpect(status().isNoContent());
    }

    private Producto producto() {
        Producto producto = new Producto();
        producto.setId(new ObjectId(ID));
        producto.setSku("SKU-001");
        producto.setNombre("Cafe");
        producto.setCategoriaId(new ObjectId(CATEGORIA_ID));
        producto.setProveedorId(new ObjectId(PROVEEDOR_ID));
        producto.setPrecioCompra(new BigDecimal("10.00"));
        producto.setPrecioVenta(new BigDecimal("15.00"));
        producto.setStockActual(new BigDecimal("10.5"));
        producto.setStockMinimo(new BigDecimal("2.00"));
        producto.setUnidadMedida("unidad");
        producto.setActivo(true);
        return producto;
    }

    private String productoJson() {
        return """
                {
                  "sku":"SKU-001",
                  "nombre":"Cafe",
                  "descripcion":"Cafe molido",
                  "categoriaId":"%s",
                  "proveedorId":"%s",
                  "precioCompra":10.00,
                  "precioVenta":15.00,
                  "stockMinimo":2.00,
                  "unidadMedida":"unidad"
                }
                """.formatted(CATEGORIA_ID, PROVEEDOR_ID);
    }
}
