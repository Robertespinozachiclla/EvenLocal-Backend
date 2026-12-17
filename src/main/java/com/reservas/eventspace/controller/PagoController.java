package com.reservas.eventspace.controller;

import java.security.Principal;
import java.util.List;

import com.reservas.eventspace.business.BusinessPago;
import com.reservas.eventspace.dto.request.RequestPago;
import com.reservas.eventspace.dto.response.ResponsePago;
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
public class PagoController {
    private final BusinessPago business;

    public PagoController(BusinessPago business) {
        this.business = business;
    }

    @PostMapping("/pago")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsePago registrar(
            Principal principal,
            @Valid @RequestBody RequestPago request) {
        return business.registrar(principal.getName(), request);
    }

    @GetMapping("/pago/reserva/{idReserva}")
    public List<ResponsePago> listar(
            Principal principal,
            @PathVariable("idReserva") String idReserva) {
        return business.listar(principal.getName(), idReserva);
    }

    @GetMapping("/admin/pago/pendientes")
    public List<ResponsePago> pendientes() {
        return business.listarPendientes();
    }

    @PatchMapping("/admin/pago/{idPago}/aprobar")
    public ResponsePago aprobar(@PathVariable("idPago") String idPago) {
        return business.aprobar(idPago);
    }

    @PatchMapping("/admin/pago/{idPago}/rechazar")
    public ResponsePago rechazar(@PathVariable("idPago") String idPago) {
        return business.rechazar(idPago);
    }
}