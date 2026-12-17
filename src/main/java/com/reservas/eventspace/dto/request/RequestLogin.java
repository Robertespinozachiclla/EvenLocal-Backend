package com.reservas.eventspace.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestLogin {
    @NotBlank(message = "Ingrese su correo")
    @Email(message = "El correo no es válido")
    private String correo;

    @NotBlank(message = "Ingrese su contraseña")
    private String contrasena;
}