package com.reservas.eventspace.controller;

import java.security.Principal;
import java.util.List;

import com.reservas.eventspace.business.BusinessBloqueoHorario;
import com.reservas.eventspace.dto.request.RequestBloqueoHorario;
import com.reservas.eventspace.dto.response.ResponseBloqueoHorario;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BloqueoHorarioController {
    private final BusinessBloqueoHorario business;

    public BloqueoHorarioController(BusinessBloqueoHorario business) {
        this.business = business;
    }

    @PostMapping("/propietario/bloqueo")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseBloqueoHorario registrar(
            Principal principal,
            @Valid @RequestBody RequestBloqueoHorario request) {
        return business.registrar(principal.getName(), request);
    }

    @GetMapping("/propietario/bloqueo/local/{idLocal}")
    public List<ResponseBloqueoHorario> listar(
            Principal principal,
            @PathVariable("idLocal") String idLocal) {
        return business.listar(principal.getName(), idLocal);
    }

    @DeleteMapping("/propietario/bloqueo/{idBloqueoHorario}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(
            Principal principal,
            @PathVariable("idBloqueoHorario") String idBloqueoHorario) {
        business.eliminar(principal.getName(), idBloqueoHorario);
    }
}