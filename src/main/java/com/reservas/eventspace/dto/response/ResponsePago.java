package com.reservas.eventspace.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
@Getter 
@Setter 
public class ResponsePago {
    private String idPago;
    private String idReserva;
    private BigDecimal monto;
    private String metodo;
    private String referenciaTransaccion;
    private LocalDateTime fechaPago;
    private String estado;

}
