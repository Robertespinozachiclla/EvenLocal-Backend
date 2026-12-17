package com.reservas.eventspace.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter
@Setter 
@Table (name = "tusuario") 
public class EntityUsuario {

    @Id
    @Column (name = "id_usuario")
    private String idUsuario;
    
    @Column (name = "nombre")
    private String nombre;

    @Column (name = "apellido")
    private String apellido;

    @Column (name = "correo", unique = true)
    private String correo;

    @Column (name = "contrasena")
    private String contrasena;  

    @Column (name = "telefono")
    private String telefono;

    @Column (name = "rol")
    private String rol;
    
    @Column (name = "estado")
    private Boolean estado;

    @Column (name = "createdAt")
    private LocalDateTime createdAt;
    
    @Column (name = "updatedAt")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "parentUsuario", cascade = CascadeType.ALL)
    private List<EntityLocal> childLocal;

    @OneToMany(mappedBy = "parentUsuario", cascade = CascadeType.ALL)
    private List<EntityReserva> childReserva;
}
