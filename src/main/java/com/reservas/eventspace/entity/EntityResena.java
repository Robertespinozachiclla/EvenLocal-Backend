package com.reservas.eventspace.entity;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tresena")
@Setter
@Getter
public class EntityResena {
    @Id
    @Column(name = "idResena")
    private String idResena;

    @Column(name = "idReserva", unique = true)
    private String idReserva;

    @Column(name = "calificacion")
    private Integer calificacion;

    @Column(name = "comentario", length = 1000)
    private String comentario;

    @Column(name = "respuesta", length = 1000)
    private String respuesta;

    @Column(name = "visible")
    private Boolean visible;

    @Column(name = "fechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fechaActualizacion")
    private LocalDateTime fechaActualizacion;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idReserva", insertable = false, updatable = false)
    private EntityReserva parentReserva;
}
