package com.reservas.eventspace.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RequestReserva {
    @NotBlank(message = "Indique el local")
    private String idLocal;

    @NotNull (message = "Ingrese la fecha de inicio")
    @Future
    private LocalDateTime fechaInicio;

    @NotNull(message = "Ingrese la fecha de fin")
    @Future
    private LocalDateTime fechaFin;

    @NotNull(message = "Ingrese la cantidad de personas")
    @Positive
    private Integer cantidadPersonas;

    @Size(max = 100)
    private List<@NotBlank @Size(max = 255) String> idServicios;

    @PositiveOrZero @Digits(integer = 8, fraction = 2)
    private BigDecimal montoEsperado;
}
