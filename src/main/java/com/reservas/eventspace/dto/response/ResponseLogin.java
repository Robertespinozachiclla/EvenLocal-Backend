package com.reservas.eventspace.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseLogin {
    private String token;

    private ResponseUsuario usuario;
}