package com.bgstock.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.bgstock.config.JacksonConfig;
import com.bgstock.model.enums.TipoMovimiento;
import com.bgstock.service.DashboardService;
import com.bgstock.service.dto.DashboardResponse;
import com.bgstock.service.dto.DashboardResponse.MovimientoResumen;

@WebMvcTest(controllers = DashboardController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(JacksonConfig.class)
class DashboardControllerTest {

    private static final String MOVIMIENTO_ID = "507f1f77bcf86cd799439019";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    void obtenerDashboardRetornaResumenRealDelServicio() throws Exception {
        when(dashboardService.obtenerResumen()).thenReturn(new DashboardResponse(
                12,
                3,
                1,
                4,
                2,
                List.of(new MovimientoResumen(
                        new ObjectId(MOVIMIENTO_ID),
                        TipoMovimiento.ENTRADA,
                        new BigDecimal("2.5"),
                        new BigDecimal("10.0"),
                        new BigDecimal("12.5"),
                        new ObjectId("507f1f77bcf86cd799439017"),
                        new ObjectId("507f1f77bcf86cd799439018"),
                        null,
                        "Compra",
                        "FAC-1",
                        LocalDateTime.of(2026, 1, 1, 10, 0)))));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProductosActivos").value(12))
                .andExpect(jsonPath("$.productosStockBajo").value(3))
                .andExpect(jsonPath("$.productosAgotados").value(1))
                .andExpect(jsonPath("$.totalCategoriasActivas").value(4))
                .andExpect(jsonPath("$.totalProveedoresActivos").value(2))
                .andExpect(jsonPath("$.movimientosRecientes[0].id").value(MOVIMIENTO_ID))
                .andExpect(jsonPath("$.movimientosRecientes[0].tipo").value("ENTRADA"));
    }
}
