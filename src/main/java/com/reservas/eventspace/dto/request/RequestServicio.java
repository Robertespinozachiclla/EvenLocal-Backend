package com.reservas.eventspace.dto.request;

import com.reservas.eventspace.dto.FichaServicio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 

public class RequestServicio {

    @NotBlank (message = "Ingrese el nombre del servicio")
    @Size (max=80)
    private String nombre;

    @Size(max = 255)
    private String descripcion;

    @Valid
    private FichaServicio ficha;
}
