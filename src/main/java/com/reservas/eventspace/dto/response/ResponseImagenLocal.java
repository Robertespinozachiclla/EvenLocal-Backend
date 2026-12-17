package com.reservas.eventspace.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 

public class ResponseImagenLocal {
    private String idImagenLocal;
    private String idLocal;
    private String urlImagen;
    private Integer orden;
}
