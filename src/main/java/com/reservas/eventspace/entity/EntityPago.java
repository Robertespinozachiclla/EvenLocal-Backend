package com.reservas.eventspace.entity;
import java.math.BigDecimal;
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
@Table(name = "tpago")
@Setter
@Getter
public class EntityPago {
    @Id
    @Column(name = "idPago")
    private String idPago;

    @Column(name = "idReserva")
    private String idReserva;

    @Column(name = "monto", precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "metodo")
    private String metodo;

    @Column(name = "referenciaTransaccion", unique = true)
    private String referenciaTransaccion;

    @Column(name = "fechaPago")
    private LocalDateTime fechaPago;

    @Column(name = "estado")
    private String estado;

    @Column(name = "fechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fechaActualizacion")
    private LocalDateTime fechaActualizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idReserva", insertable = false, updatable = false)
    private EntityReserva parentReserva;
}
