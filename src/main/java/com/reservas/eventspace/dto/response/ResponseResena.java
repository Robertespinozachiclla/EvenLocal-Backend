package com.reservas.eventspace.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ResponseResena {
    private String idResena;
    private String idReserva;
    private Integer calificacion;
    private String comentario;
    private String respuesta;
    private Boolean visible;
}
