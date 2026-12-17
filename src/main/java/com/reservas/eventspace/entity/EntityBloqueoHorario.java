package com.reservas.eventspace.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "tbloqueohorario")
@Getter 
@Setter 

public class EntityBloqueoHorario {
    @Id
    @Column (name = "idBloqueoHorario") 
    private String idBloqueoHorario;
    
    @Column (name = "idLocal")
    private String idLocal;

    @Column (name = "fechaInicio")
    private LocalDateTime fechaInicio;

    @Column (name = "fechaFin")
    private LocalDateTime fechaFin;

    @Column (name = "motivo")
    private String motivo;

    @Column (name = "createdAt")
    private LocalDateTime createdAt;

    @Column (name = "updatedAt")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idLocal", insertable = false, updatable = false)
    private EntityLocal parentLocal;
}

