package com.reservas.eventspace.dto.response;

import java.math.BigDecimal;

import com.reservas.eventspace.dto.FichaServicio;
import com.reservas.eventspace.staticdata.UnidadCobroServicio;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ResponseServicio {

    private String idServicio;
    private String nombre;
    private String descripcion;
    private FichaServicio ficha;
    private BigDecimal precioAdicional;
    private UnidadCobroServicio unidadCobro;
}
