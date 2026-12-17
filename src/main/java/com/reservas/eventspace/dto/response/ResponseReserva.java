package com.reservas.eventspace.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.reservas.eventspace.dto.ServicioReservado;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ResponseReserva {
private String idReserva;
    private String idUsuario;
    private String idLocal;
    private String nombreLocal;
    private String whatsappPropietario;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Integer cantidadPersonas;
    private BigDecimal precioPorHora;
    private BigDecimal montoTotal;
    private List<ServicioReservado> serviciosReservados;
    private LocalDateTime fechaExpiracion;
    private String estado;
}
