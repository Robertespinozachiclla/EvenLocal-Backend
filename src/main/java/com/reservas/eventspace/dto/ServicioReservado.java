package com.reservas.eventspace.dto;

import java.math.BigDecimal;

import com.reservas.eventspace.staticdata.UnidadCobroServicio;

public record ServicioReservado(String idServicio, String nombre, UnidadCobroServicio unidadCobro,
        BigDecimal precioUnitario, BigDecimal subtotal) {
}
