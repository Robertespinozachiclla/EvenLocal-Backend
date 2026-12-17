package com.reservas.eventspace.dto.response;

import java.time.LocalDateTime;

import com.reservas.eventspace.staticdata.EnumEstadoSolicitudPropietario;

public record ResponseSolicitudPropietario(String idUsuario, String razonSocial, String ruc, String direccionFiscal,
        String representante, String correoContacto, String telefonoContacto, EnumEstadoSolicitudPropietario estado,
        String motivoRechazo, LocalDateTime fechaEnvio, LocalDateTime fechaRevision) {
}
