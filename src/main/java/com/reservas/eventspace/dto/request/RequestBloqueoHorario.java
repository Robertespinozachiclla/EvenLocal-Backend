package com.reservas.eventspace.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RequestBloqueoHorario {

    @NotBlank(message = "Indique el local")
    private String idLocal;

    @NotNull (message = "Ingrese la fecha de inicio")
    @Future
    private LocalDateTime fechaInicio;

    @NotNull(message = "Ingrese la fecha de fin")
    @Future
    private LocalDateTime fechaFin;

    @Size(max = 255)
    private String motivo;
}
