package com.reservas.eventspace.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.reservas.eventspace.staticdata.UnidadCobroServicio;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "tlocalservicio")
@Getter 
@Setter 
public class EntityLocalServicio {
    @Id 
    @Column (name = "idLocalServicio")
    private String idLocalServicio;

    @Column (name = "idLocal")
    private String idLocal;

    @Column (name = "idServicio")
    private String idServicio;

    @Column(length = 80)
    private String nombrePersonalizado;

    @Column(length = 255)
    private String descripcionPersonalizada;

    @Column(precision = 10, scale = 2)
    private BigDecimal precioAdicional;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private UnidadCobroServicio unidadCobro;

    @Column (name = "createdAt")
    private LocalDateTime createdAt;

    @Column (name = "updatedAt")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idLocal", insertable = false, updatable = false)
    private EntityLocal parentLocal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idServicio", insertable = false, updatable = false)
    private EntityServicio parentServicio;
}   
