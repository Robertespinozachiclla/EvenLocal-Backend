package com.reservas.eventspace.dto.request;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.Valid;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RequestLocal {
    @NotBlank(message = "Ingrese el nombre del local")
    @Size(max = 120)
    private String nombre;

    @Size(max = 2000)
    private String descripcion;

    @NotBlank(message = "Ingrese la dirección")
    private String direccion;

    @jakarta.validation.constraints.Pattern(regexp = "(?:\\+?[1-9][0-9]{7,14})?")
    private String whatsappReservas;

    @NotBlank(message = "Ingrese el distrito")
    private String distrito;

    @NotBlank(message = "Ingrese la ciudad")
    private String ciudad;

    @DecimalMin("-90")
    @DecimalMax("90")
    @Digits(integer = 2, fraction = 6)
    private BigDecimal latitud;

    @DecimalMin("-180")
    @DecimalMax("180")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal longitud;

    @JsonIgnore
    private boolean coordenadasEnviadas;

    @NotNull(message = "Ingrese la capacidad")
    @Positive
    private Integer capacidad;

    @NotNull (message = "Ingrese el precio por hora")
    @Positive
    @Digits(integer = 8, fraction = 2)
    private BigDecimal precioPorHora;

    @NotBlank(message = "Elija el tipo de reserva")
    private String tipoReserva;

    @NotBlank(message = "Elija la política de cancelación")
    private String politicaCancelacion;

    private List<String> idServicios;

    @Size(max = 100)
    private List<@NotNull @Valid ConfiguracionServicioLocal> serviciosConfigurados;

    public void setLatitud(BigDecimal latitud) {
        this.latitud = latitud;
        coordenadasEnviadas = true;
    }

    public void setLongitud(BigDecimal longitud) {
        this.longitud = longitud;
        coordenadasEnviadas = true;
    }
}
