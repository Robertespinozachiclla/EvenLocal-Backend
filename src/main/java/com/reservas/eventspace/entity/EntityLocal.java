package com.reservas.eventspace.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;


@Entity 
@Table (name ="tlocal")
@Getter 
@Setter 
public class EntityLocal {
    @Id 
    @Column (name = "idLocal")
    private String idLocal;

    @Column (name = "idUsuario")
    private String idUsuario;

    @Column (name = "nombre")
    private String nombre;

    @Column (name = "descripcion", length = 2000)
    private String descripcion;

    @Column (name = "direccion")
    private String direccion;

    @Column(length = 15)
    private String whatsappReservas;

    @Column (name = "distrito")
    private String distrito;

    @Column (name = "ciudad")
    private String ciudad;

    @Column(precision = 9, scale = 6)
    private BigDecimal latitud;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitud;

    @Column (name = "capacidad")
    private Integer capacidad;

    @Column (name = "precioPorHora", precision = 10, scale = 2)
    private BigDecimal precioPorHora;

    @Column (name = "tipoReserva")
    private String tipoReserva;

    @Column (name = "PolitcasCancelacion")
    private String politicasCancelacion;

    @Column (name ="motivoRechazo",length = 2000)
    private String motivoRechazo;
    
    @Column (name = "estado")
    private String estado;

    @Column(name = "createdAt")
    private LocalDateTime createdAt;

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuario", insertable = false, updatable = false)
    private EntityUsuario parentUsuario;

    @OneToMany(mappedBy = "parentLocal", cascade = CascadeType.ALL)
    private List<EntityImagenLocal> childImagenLocal;

    @OneToMany(mappedBy = "parentLocal", cascade = CascadeType.ALL)
    private List<EntityLocalServicio> childLocalServicio;

    @OneToMany(mappedBy = "parentLocal", cascade = CascadeType.ALL)
    private List<EntityBloqueoHorario> childBloqueoHorario;

    @OneToMany(mappedBy = "parentLocal", cascade = CascadeType.ALL)
    private List<EntityReserva> childReserva;

    public String getPoliticaCancelacion() {
        return politicasCancelacion;
    }
}
