package com.reservas.eventspace.entity;

import java.time.LocalDateTime;

import com.reservas.eventspace.staticdata.EnumEstadoSolicitudPropietario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tsolicitudpropietario")
@Getter
@Setter
public class EntitySolicitudPropietario {
    @Id
    @Column(name = "id_usuario")
    private String idUsuario;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario")
    private EntityUsuario usuario;

    @Column(nullable = false, length = 150)
    private String razonSocial;
    @Column(nullable = false, length = 11)
    private String ruc;
    @Column(nullable = false, length = 250)
    private String direccionFiscal;
    @Column(nullable = false, length = 120)
    private String representante;
    @Column(nullable = false, length = 150)
    private String correoContacto;
    @Column(nullable = false, length = 25)
    private String telefonoContacto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EnumEstadoSolicitudPropietario estado;

    @Column(length = 500)
    private String motivoRechazo;
    @Column(nullable = false)
    private LocalDateTime fechaEnvio;
    private LocalDateTime fechaRevision;
}
