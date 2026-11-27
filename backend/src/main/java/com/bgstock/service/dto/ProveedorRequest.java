package com.bgstock.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProveedorRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 50) String identificacionFiscal,
        @Size(max = 150) String contacto,
        @Email @Size(max = 150) String correo,
        @Size(max = 30) String telefono,
        @Size(max = 250) String direccion) {
}
