package com.reservas.eventspace.controller;

import java.security.Principal;

import com.reservas.eventspace.business.BusinessUsuario;
import com.reservas.eventspace.dto.request.RequestUsuario;
import com.reservas.eventspace.dto.response.ResponseUsuario;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsuarioController {
    private final BusinessUsuario business;

    public UsuarioController(BusinessUsuario business) {
        this.business = business;
    }

    @PostMapping("/usuario/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseUsuario registrar(@Valid @RequestBody RequestUsuario request) {
        return business.registrar(request);
    }

    @GetMapping("/usuario/perfil")
    public ResponseUsuario perfil(Principal principal) {
        return business.obtener(principal.getName());
    }
}