package com.reservas.eventspace.controller;

import java.util.List;

import com.reservas.eventspace.business.BusinessServicio;
import com.reservas.eventspace.dto.request.RequestServicio;
import com.reservas.eventspace.dto.response.ResponseServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ServicioController {
    private final BusinessServicio business;

    public ServicioController(BusinessServicio business) {
        this.business = business;
    }

    @GetMapping("/servicio/publico/listar")
    public List<ResponseServicio> listar() {
        return business.listar();
    }

    @PostMapping("/admin/servicio")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseServicio registrar(@Valid @RequestBody RequestServicio request) {
        return business.registrar(request);
    }

    @PutMapping("/admin/servicio/{idServicio}")
    public ResponseServicio actualizar(
            @PathVariable("idServicio") String idServicio,
            @Valid @RequestBody RequestServicio request) {
        return business.actualizar(idServicio, request);
    }
}