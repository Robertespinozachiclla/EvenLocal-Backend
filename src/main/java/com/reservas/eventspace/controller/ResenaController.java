package com.reservas.eventspace.controller;

import java.security.Principal;
import java.util.List;

import com.reservas.eventspace.business.BusinessResena;
import com.reservas.eventspace.dto.request.RequestResena;
import com.reservas.eventspace.dto.response.ResponseResena;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ResenaController {
    private final BusinessResena business;

    public ResenaController(BusinessResena business) {
        this.business = business;
    }

    @GetMapping("/local/publico/{idLocal}/resenas")
    public List<ResponseResena> listar(@PathVariable("idLocal") String idLocal) {
        return business.listarPorLocal(idLocal);
    }

    @PostMapping("/resena")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseResena registrar(
            Principal principal,
            @Valid @RequestBody RequestResena request) {
        return business.registrar(principal.getName(), request);
    }

    @PatchMapping("/propietario/resena/{idResena}/responder")
    public ResponseResena responder(
            Principal principal,
            @PathVariable("idResena") String idResena,
            @RequestParam("respuesta") String respuesta) {
        return business.responder(principal.getName(), idResena, respuesta);
    }

    @PatchMapping("/admin/resena/{idResena}/visibilidad")
    public ResponseResena cambiarVisibilidad(
            @PathVariable("idResena") String idResena,
            @RequestParam("visible") boolean visible) {
        return business.cambiarVisibilidad(idResena, visible);
    }
}