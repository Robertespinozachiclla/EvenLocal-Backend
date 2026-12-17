package com.reservas.eventspace.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RequestSolicitudPropietario(
        @NotBlank @Size(max = 150) String razonSocial,
        @NotBlank @Pattern(regexp = "[0-9]{11}", message = "El RUC debe tener 11 dígitos") String ruc,
        @NotBlank @Size(max = 250) String direccionFiscal,
        @NotBlank @Size(max = 120) String representante,
        @NotBlank @Email @Size(max = 150) String correoContacto,
        @NotBlank @Pattern(regexp = "[+0-9 ()-]{7,25}") String telefonoContacto) {
}
