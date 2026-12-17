package com.reservas.eventspace.controller;

import java.security.Principal;
import java.util.List;

import com.reservas.eventspace.business.BusinessReserva;
import com.reservas.eventspace.dto.request.RequestReserva;
import com.reservas.eventspace.dto.response.ResponseReserva;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReservaController {
    private final BusinessReserva business;

    public ReservaController(BusinessReserva business) {
        this.business = business;
    }

    @PostMapping("/reserva")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseReserva reservar(
            Principal principal,
            @Valid @RequestBody RequestReserva request) {
        return business.reservar(principal.getName(), request);
    }

    @GetMapping("/reserva/mis-reservas")
    public List<ResponseReserva> misReservas(Principal principal) {
        return business.listarDelCliente(principal.getName());
    }

    @PatchMapping("/reserva/{idReserva}/cancelar")
    public ResponseReserva cancelar(
            Principal principal,
            @PathVariable("idReserva") String idReserva) {
        return business.cancelar(principal.getName(), idReserva);
    }

    @GetMapping("/propietario/reserva")
    public List<ResponseReserva> recibidas(Principal principal) {
        return business.listarDelPropietario(principal.getName());
    }

    @PatchMapping("/propietario/reserva/{idReserva}/aceptar")
    public ResponseReserva aceptar(
            Principal principal,
            @PathVariable("idReserva") String idReserva) {
        return business.aceptar(principal.getName(), idReserva);
    }

    @PatchMapping("/propietario/reserva/{idReserva}/rechazar")
    public ResponseReserva rechazar(
            Principal principal,
            @PathVariable("idReserva") String idReserva) {
        return business.rechazar(principal.getName(), idReserva);
    }
}