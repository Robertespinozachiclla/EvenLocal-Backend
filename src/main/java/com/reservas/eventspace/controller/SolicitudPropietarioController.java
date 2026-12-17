package com.reservas.eventspace.controller;

import java.security.Principal;
import java.util.List;

import com.reservas.eventspace.business.BusinessSolicitudPropietario;
import com.reservas.eventspace.dto.request.RequestRevisionPropietario;
import com.reservas.eventspace.dto.request.RequestSolicitudPropietario;
import com.reservas.eventspace.dto.response.ResponseSolicitudPropietario;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SolicitudPropietarioController {
    private final BusinessSolicitudPropietario business;

    public SolicitudPropietarioController(BusinessSolicitudPropietario business) {
        this.business = business;
    }

    @GetMapping("/usuario/solicitud-propietario")
    public ResponseEntity<ResponseSolicitudPropietario> consultar(Principal principal) {
        return business.consultar(principal.getName()).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/usuario/solicitud-propietario")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseSolicitudPropietario enviar(Principal principal, @Valid @RequestBody RequestSolicitudPropietario datos) {
        return business.enviar(principal.getName(), datos);
    }

    @GetMapping("/admin/solicitudes-propietario")
    public List<ResponseSolicitudPropietario> pendientes() {
        return business.listarPendientes();
    }

    @PatchMapping("/admin/solicitudes-propietario/{idUsuario}")
    public ResponseSolicitudPropietario revisar(@PathVariable("idUsuario") String idUsuario,
            @Valid @RequestBody RequestRevisionPropietario decision) {
        return business.revisar(idUsuario, decision.aprobar(), decision.fechaEnvio(), decision.motivo());
    }
}
