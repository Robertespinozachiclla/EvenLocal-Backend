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
@Table (name = "timagenlocal") 
@Getter 
@Setter 

public class EntityImagenLocal {

    @Id 
    @Column (name = "idImagenLocal")
    private String idImagenLocal;

    @Column (name = "idLocal")
    private String idLocal;

    @Column (name = "urlImagen", length = 500)
    private String urlImagen;

    @Column (name = "orden")
    private Integer orden;

    @Column (name = "createdAt")
    private LocalDateTime createdAt;

    @Column (name = "updatedAt")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idLocal", insertable = false, updatable = false)
    private EntityLocal parentLocal;
}
