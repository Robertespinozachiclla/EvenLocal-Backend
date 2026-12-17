package com.reservas.eventspace.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FichaServicio(
        @NotNull Categoria categoria,
        @Positive @Digits(integer = 8, fraction = 2) BigDecimal precioPorPersona,
        @Positive @Digits(integer = 3, fraction = 2) BigDecimal duracionHoras,
        @Size(max = 24) List<@NotNull @Valid Seccion> secciones,
        @Size(max = 40) List<@NotNull @Valid Botella> botellas) {

    public enum Categoria { CATERING, BARRA, COMPLEMENTO, GENERAL }

    public record Seccion(@NotBlank @Size(max = 90) String titulo,
            @NotBlank @Size(max = 1000) String detalle) {
    }

    public record Botella(@NotBlank @Size(max = 120) String nombre,
            @Positive @Digits(integer = 8, fraction = 2) BigDecimal precio) {
    }
}
