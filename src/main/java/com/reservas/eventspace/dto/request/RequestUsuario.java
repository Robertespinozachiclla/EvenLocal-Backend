package com.reservas.eventspace.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RequestUsuario {
    @NotBlank(message = "El campo 'nombre' no puede estar vacío")
    @Size (max =80)
    private String nombre;

    @NotBlank(message = "El campo 'apellido' no puede estar vacío")
    @Size (max =80) 
    private String apellido;

    @NotBlank(message = "El campo 'correo' no puede estar vacío")
    @Email(message = "El correo no es valido")
    private String correo;

    @NotBlank(message = "ingrese se contraseña")
    @Size (min =8,max=72,message = "la contraseña debe tener al menos 8 caracteres")
    private String contrasena;

    @Size(min=9,max=20,message = "el telefono debe de contener al menos 9 caracteres")
    private String telefono;
}
