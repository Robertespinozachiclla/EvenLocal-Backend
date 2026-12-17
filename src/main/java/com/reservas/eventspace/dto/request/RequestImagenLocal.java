package com.reservas.eventspace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RequestImagenLocal {
    @NotBlank(message = "Indique el local")
    private String idLocal;

    @NotBlank(message = "Ingrese la dirección de la imagen")
    @Size(max = 500)
    private String urlImagen;

    @PositiveOrZero
    private Integer orden;
}
