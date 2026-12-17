package com.reservas.eventspace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class RequestPago {
    @NotBlank(message = "Indique la reserva")
    private String idReserva;

    @NotBlank(message = "Elija el método de pago")
    private String metodo;

    @Size(max = 100)
    private String referenciaTransaccion;
}
