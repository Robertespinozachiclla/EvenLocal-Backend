package com.reservas.eventspace.dto.request;

import java.math.BigDecimal;

import com.reservas.eventspace.staticdata.UnidadCobroServicio;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ConfiguracionServicioLocal(
        @NotBlank @Size(max = 255) String idServicio,
        @Size(max = 80) String nombre,
        @Size(max = 255) String descripcion,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal precioAdicional,
        @NotNull UnidadCobroServicio unidadCobro) {
}
