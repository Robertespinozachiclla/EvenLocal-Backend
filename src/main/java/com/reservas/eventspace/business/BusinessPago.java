package com.reservas.eventspace.business;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import com.reservas.eventspace.dto.request.RequestPago;
import com.reservas.eventspace.dto.response.ResponsePago;
import com.reservas.eventspace.entity.EntityPago;
import com.reservas.eventspace.entity.EntityReserva;
import com.reservas.eventspace.repository.RepositoryPago;
import com.reservas.eventspace.staticdata.EnumEstadoPago;
import com.reservas.eventspace.staticdata.EnumEstadoReserva;
import com.reservas.eventspace.staticdata.EnumMetodoPago;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessPago {
    private static final ZoneId ZONA_LOCAL = ZoneId.of("America/Lima");

    private final RepositoryPago repoPago;
    private final BusinessReserva businessReserva;

    public BusinessPago(RepositoryPago repoPago, BusinessReserva businessReserva) {
        this.repoPago = repoPago;
        this.businessReserva = businessReserva;
    }

    /** El cliente informa su pago por el total. Queda pendiente de verificación. */
    @Transactional
    public ResponsePago registrar(String idUsuario, RequestPago request) {
        EntityReserva reserva = businessReserva.buscar(request.getIdReserva());

        if (!reserva.getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La reserva no le pertenece");
        }

        validarPagable(reserva);

        EnumMetodoPago metodo = EnumMetodoPago.fromValue(request.getMetodo());

        if (metodo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Método de pago no válido");
        }

        String referencia = request.getReferenciaTransaccion() == null || request.getReferenciaTransaccion().isBlank()
                ? null
                : request.getReferenciaTransaccion().trim();

        if (metodo == EnumMetodoPago.TRANSFERENCIA && referencia == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingrese el número de la transferencia");
        }
        if (referencia != null && repoPago.existsByReferenciaTransaccion(referencia)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esa referencia ya fue registrada");
        }
        if (repoPago.existsByIdReservaAndEstado(reserva.getIdReserva(), EnumEstadoPago.PENDIENTE.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya hay un pago en verificación");
        }

        LocalDateTime ahora = LocalDateTime.now(ZONA_LOCAL);

        EntityPago entity = new EntityPago();
        entity.setIdPago(UUID.randomUUID().toString());
        entity.setIdReserva(reserva.getIdReserva());
        entity.setMonto(reserva.getMontoTotal());
        entity.setMetodo(metodo.name());
        entity.setReferenciaTransaccion(referencia);
        entity.setEstado(EnumEstadoPago.PENDIENTE.name());
        entity.setFechaCreacion(ahora);
        entity.setFechaActualizacion(ahora);

        repoPago.save(entity);

        // Da un nuevo plazo para que el pago sea verificado
        reserva.setFechaExpiracion(businessReserva.calcularExpiracion(reserva.getFechaInicio()));
        businessReserva.cambiarEstado(reserva, EnumEstadoReserva.ACEPTADA);

        return convertir(entity);
    }

    /** Administrador: aprueba el pago y confirma la reserva. */
    @Transactional
    public ResponsePago aprobar(String idPago) {
        EntityPago entity = buscarPendiente(idPago);
        EntityReserva reserva = businessReserva.buscar(entity.getIdReserva());

        validarPagable(reserva);

        LocalDateTime ahora = LocalDateTime.now(ZONA_LOCAL);
        entity.setEstado(EnumEstadoPago.APROBADO.name());
        entity.setFechaPago(ahora);
        entity.setFechaActualizacion(ahora);
        repoPago.save(entity);

        businessReserva.cambiarEstado(reserva, EnumEstadoReserva.CONFIRMADA);

        return convertir(entity);
    }

    /** Administrador. El cliente puede volver a intentar dentro del plazo. */
    @Transactional
    public ResponsePago rechazar(String idPago) {
        EntityPago entity = buscarPendiente(idPago);
        entity.setEstado(EnumEstadoPago.RECHAZADO.name());
        entity.setFechaActualizacion(LocalDateTime.now(ZONA_LOCAL));
        repoPago.save(entity);
        return convertir(entity);
    }

    /** Visible para el cliente y el propietario del local. */
    @Transactional(readOnly = true)
    public List<ResponsePago> listar(String idUsuario, String idReserva) {
        EntityReserva reserva = businessReserva.buscar(idReserva);

        if (!reserva.getIdUsuario().equals(idUsuario)
                && !businessReserva.buscarLocal(reserva.getIdLocal()).getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede ver estos pagos");
        }

        return repoPago.findByIdReserva(idReserva).stream().map(this::convertir).toList();
    }

    /** Administrador. */
    @Transactional(readOnly = true)
    public List<ResponsePago> listarPendientes() {
        return repoPago.findByEstado(EnumEstadoPago.PENDIENTE.name())
                .stream()
                .map(this::convertir)
                .toList();
    }

    private void validarPagable(EntityReserva reserva) {
        if (!EnumEstadoReserva.ACEPTADA.name().equals(reserva.getEstado())
                || !reserva.getFechaExpiracion().isAfter(LocalDateTime.now(ZONA_LOCAL))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva no está esperando un pago");
        }
    }

    private EntityPago buscarPendiente(String idPago) {
        EntityPago entity = repoPago.findById(idPago)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pago no encontrado"));

        if (!EnumEstadoPago.PENDIENTE.name().equals(entity.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El pago ya fue revisado");
        }

        return entity;
    }

    private ResponsePago convertir(EntityPago entity) {
        ResponsePago response = new ResponsePago();
        response.setIdPago(entity.getIdPago());
        response.setIdReserva(entity.getIdReserva());
        response.setMonto(entity.getMonto());
        response.setMetodo(entity.getMetodo());
        response.setReferenciaTransaccion(entity.getReferenciaTransaccion());
        response.setFechaPago(entity.getFechaPago());
        response.setEstado(entity.getEstado());
        return response;
    }
}