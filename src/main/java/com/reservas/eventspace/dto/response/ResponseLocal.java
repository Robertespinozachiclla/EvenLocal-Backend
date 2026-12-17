package com.reservas.eventspace.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter

public class ResponseLocal {
    private String idLocal;
    private String idUsuario;
    private String nombre;
    private String descripcion;
    private String direccion;
    private String whatsappReservas;
    private String distrito;
    private String ciudad;
    private BigDecimal latitud;
    private BigDecimal longitud;
    private Integer capacidad;
    private BigDecimal precioPorHora;
    private String tipoReserva;
    private String politicaCancelacion;
    private String motivoRechazo;
    private String estado;
    private List<ResponseServicio> servicios;
    private List<ResponseImagenLocal> imagenes;
}
