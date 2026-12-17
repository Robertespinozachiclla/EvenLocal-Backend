package com.reservas.eventspace.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RequestRevisionPropietario(@NotNull Boolean aprobar, @NotNull LocalDateTime fechaEnvio,
        @Size(max = 500) String motivo) {
}
