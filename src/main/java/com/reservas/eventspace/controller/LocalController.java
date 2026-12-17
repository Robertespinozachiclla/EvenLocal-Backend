package com.reservas.eventspace.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import com.reservas.eventspace.business.BusinessLocal;
import com.reservas.eventspace.business.BusinessReserva;
import com.reservas.eventspace.dto.request.RequestLocal;
import com.reservas.eventspace.dto.response.HorarioOcupado;
import com.reservas.eventspace.dto.response.LocalPopular;
import com.reservas.eventspace.dto.response.ResponseLocal;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocalController {
    private final BusinessLocal business;
    private final BusinessReserva reservas;

    public LocalController(BusinessLocal business, BusinessReserva reservas) {
        this.business = business;
        this.reservas = reservas;
    }

    @GetMapping("/local/publico/buscar")
    public List<ResponseLocal> buscar(
            @RequestParam(value = "texto", required = false) String texto,
            @RequestParam(value = "ciudad", required = false) String ciudad,
            @RequestParam(value = "distrito", required = false) String distrito,
            @RequestParam(value = "personas", required = false) Integer personas,
            @RequestParam(value = "precioMaximo", required = false) BigDecimal precioMaximo) {
        return business.buscarPublicos(texto, ciudad, distrito, personas, precioMaximo);
    }

    @GetMapping("/local/publico/mas-reservados")
    public List<LocalPopular> listarMasReservados() {
        return business.listarMasReservados();
    }

    @GetMapping("/local/publico/{idLocal}")
    public ResponseLocal obtener(@PathVariable("idLocal") String idLocal) {
        return business.obtenerPublico(idLocal);
    }

    @GetMapping("/local/publico/{idLocal}/disponibilidad")
    public List<HorarioOcupado> consultarDisponibilidad(
            @PathVariable("idLocal") String idLocal,
            @RequestParam("desde") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam("hasta") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reservas.consultarDisponibilidad(idLocal, desde, hasta);
    }

    @PostMapping("/local/publicar")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseLocal publicar(
            Principal principal,
            @Valid @RequestBody RequestLocal request) {
        return business.publicar(principal.getName(), request);
    }

    @GetMapping("/propietario/local")
    public List<ResponseLocal> misLocales(Principal principal) {
        return business.listarDelPropietario(principal.getName());
    }

    @PutMapping("/propietario/local/{idLocal}")
    public ResponseLocal actualizar(
            Principal principal,
            @PathVariable("idLocal") String idLocal,
            @Valid @RequestBody RequestLocal request) {
        return business.actualizar(principal.getName(), idLocal, request);
    }

    @PatchMapping("/propietario/local/{idLocal}/pausar")
    public ResponseLocal pausar(
            Principal principal,
            @PathVariable("idLocal") String idLocal) {
        return business.pausar(principal.getName(), idLocal);
    }

    @PatchMapping("/propietario/local/{idLocal}/reactivar")
    public ResponseLocal reactivar(
            Principal principal,
            @PathVariable("idLocal") String idLocal) {
        return business.reactivar(principal.getName(), idLocal);
    }

    @GetMapping("/admin/local/pendientes")
    public List<ResponseLocal> pendientes() {
        return business.listarPendientes();
    }

    @PatchMapping("/admin/local/{idLocal}/aprobar")
    public ResponseLocal aprobar(@PathVariable("idLocal") String idLocal) {
        return business.aprobar(idLocal);
    }

    @PatchMapping("/admin/local/{idLocal}/rechazar")
    public ResponseLocal rechazar(
            @PathVariable("idLocal") String idLocal,
            @RequestParam("motivo") String motivo) {
        return business.rechazar(idLocal, motivo);
    }
}
