package com.bgstock.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bgstock.controller.dto.RegistrarMovimientoWebRequest;
import com.bgstock.model.Movimiento;
import com.bgstock.security.UsuarioPrincipal;
import com.bgstock.service.InventarioService;
import com.bgstock.service.dto.RegistrarMovimientoRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/movimientos")
@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
public class MovimientoController {

    private final InventarioService inventarioService;

    public MovimientoController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping
    public List<Movimiento> listar() {
        return inventarioService.listarMovimientos();
    }

    @PostMapping
    public ResponseEntity<Movimiento> registrar(
            @AuthenticationPrincipal UsuarioPrincipal principal,
            @Valid @RequestBody RegistrarMovimientoWebRequest request) {
        RegistrarMovimientoRequest solicitud = new RegistrarMovimientoRequest(
                request.productoId(),
                principal.id(),
                request.proveedorId(),
                request.tipo(),
                request.cantidad(),
                request.motivo(),
                request.referencia());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventarioService.registrarMovimiento(solicitud));
    }
}
