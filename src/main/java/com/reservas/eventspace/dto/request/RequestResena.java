package com.reservas.eventspace.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter             
@Setter 
public class RequestResena {
    @NotBlank(message = "Indique la reserva")
    private String idReserva;

    @NotNull (message = "Ingrese la calificación")
    @Min(1)
    @Max(5)
    private Integer calificacion;

    @Size(max = 1000)
    private String comentario;

}
