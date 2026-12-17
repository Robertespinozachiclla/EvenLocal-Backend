package com.reservas.eventspace.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.reservas.eventspace.dto.ServicioReservado;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "treserva")
@Getter 
@Setter 
public class EntityReserva {
    @Id 
    @Column (name = "idReserva")
    private String idReserva;

    @Column (name = "idLocal")
    private String idLocal;

    @Column (name = "idUsuario")
    private String idUsuario;

    @Column(name = "fechaInicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fechaFin")
    private LocalDateTime fechaFin;

    @Column(name = "cantidadPersonas")
    private Integer cantidadPersonas;

    @Column(name = "precioPorHora", precision = 10, scale = 2)
    private BigDecimal precioPorHora;

    @Column(name = "montoTotal", precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<ServicioReservado> serviciosReservados;

    @Column(name = "fechaExpiracion")
    private LocalDateTime fechaExpiracion;

    @Column(name = "estado")
    private String estado;

    @Version 
    @Column(name = "version")
    private Integer version;

    @Column(name = "fechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fechaActualizacion")
    private LocalDateTime fechaActualizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuario", insertable = false, updatable = false)
    private EntityUsuario parentUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idLocal", insertable = false, updatable = false)
    private EntityLocal parentLocal;

    @OneToMany(mappedBy = "parentReserva", cascade = CascadeType.ALL)
    private List<EntityPago> childPago;

    @OneToOne(mappedBy = "parentReserva", cascade = CascadeType.ALL)
    private EntityResena childResena;
}
