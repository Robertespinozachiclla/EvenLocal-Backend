package com.reservas.eventspace.dto.response;

import java.time.LocalDateTime;

public record HorarioOcupado(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
}
