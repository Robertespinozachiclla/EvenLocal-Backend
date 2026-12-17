package com.reservas.eventspace.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ResponseBloqueoHorario {
private String idBloqueoHorario;
    private String idLocal;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private String motivo;
}
