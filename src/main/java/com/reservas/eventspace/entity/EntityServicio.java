package com.reservas.eventspace.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.reservas.eventspace.dto.FichaServicio;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity 
@Table (name = "tservicio")
@Setter 
@Getter

public class EntityServicio {
    @Id 
    @Column (name = "id_servicio")
    private String idServicio;
    
    @Column (name = "nombre", unique = true)
    private String nombre;
    
    @Column (name = "descripcion")
    private String descripcion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ficha")
    private FichaServicio ficha;
    
    @Column(name = "createdAt")
    private LocalDateTime createdAt;

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    @OneToMany (mappedBy = "parentServicio", cascade = CascadeType.ALL)
    private List<EntityLocalServicio> childLocalServicio;
}
