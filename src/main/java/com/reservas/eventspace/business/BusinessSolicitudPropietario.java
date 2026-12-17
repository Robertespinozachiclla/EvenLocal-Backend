package com.reservas.eventspace.business;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.reservas.eventspace.dto.request.RequestSolicitudPropietario;
import com.reservas.eventspace.dto.response.ResponseSolicitudPropietario;
import com.reservas.eventspace.entity.EntitySolicitudPropietario;
import com.reservas.eventspace.entity.EntityUsuario;
import com.reservas.eventspace.repository.RepositorySolicitudPropietario;
import com.reservas.eventspace.repository.RepositoryUsuario;
import com.reservas.eventspace.staticdata.EnumEstadoSolicitudPropietario;
import com.reservas.eventspace.staticdata.EnumRole;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessSolicitudPropietario {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private final RepositoryUsuario usuarios;
    private final RepositorySolicitudPropietario solicitudes;

    public BusinessSolicitudPropietario(RepositoryUsuario usuarios, RepositorySolicitudPropietario solicitudes) {
        this.usuarios = usuarios;
        this.solicitudes = solicitudes;
    }

    @Transactional(readOnly = true)
    public Optional<ResponseSolicitudPropietario> consultar(String idUsuario) {
        return solicitudes.findById(idUsuario).map(this::convertir);
    }

    @Transactional
    public ResponseSolicitudPropietario enviar(String idUsuario, RequestSolicitudPropietario datos) {
        EntityUsuario cliente = bloquearCliente(idUsuario);
        EntitySolicitudPropietario solicitud = solicitudes.findById(idUsuario).orElseGet(EntitySolicitudPropietario::new);
        if (solicitud.getEstado() != null && solicitud.getEstado() != EnumEstadoSolicitudPropietario.RECHAZADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya hay una solicitud de propietario registrada");
        }

        solicitud.setUsuario(cliente);
        solicitud.setRazonSocial(datos.razonSocial().trim());
        solicitud.setRuc(datos.ruc());
        solicitud.setDireccionFiscal(datos.direccionFiscal().trim());
        solicitud.setRepresentante(datos.representante().trim());
        solicitud.setCorreoContacto(datos.correoContacto().trim().toLowerCase(Locale.ROOT));
        solicitud.setTelefonoContacto(datos.telefonoContacto().trim());
        solicitud.setEstado(EnumEstadoSolicitudPropietario.PENDIENTE);
        solicitud.setFechaEnvio(LocalDateTime.now(LIMA).truncatedTo(ChronoUnit.MICROS));
        solicitud.setFechaRevision(null);
        solicitud.setMotivoRechazo(null);
        return convertir(solicitudes.save(solicitud));
    }

    @Transactional(readOnly = true)
    public List<ResponseSolicitudPropietario> listarPendientes() {
        return solicitudes.findByEstadoOrderByFechaEnvioAsc(EnumEstadoSolicitudPropietario.PENDIENTE)
                .stream().map(this::convertir).toList();
    }

    @Transactional
    public ResponseSolicitudPropietario revisar(String idUsuario, boolean aprobar, LocalDateTime fechaEnvio, String motivo) {
        EntityUsuario cliente = bloquearCliente(idUsuario);
        EntitySolicitudPropietario solicitud = solicitudes.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));
        if (solicitud.getEstado() != EnumEstadoSolicitudPropietario.PENDIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud ya fue revisada");
        }
        if (!solicitud.getFechaEnvio().equals(fechaEnvio)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La empresa envió una versión nueva. Revisa sus datos actualizados");
        }
        if (!aprobar && (motivo == null || motivo.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indica el motivo del rechazo");
        }

        LocalDateTime ahora = LocalDateTime.now(LIMA);
        solicitud.setFechaRevision(ahora);
        if (aprobar) {
            solicitud.setEstado(EnumEstadoSolicitudPropietario.APROBADA);
            cliente.setRol(EnumRole.PROPIETARIO.getCode());
            cliente.setUpdatedAt(ahora);
        } else {
            solicitud.setEstado(EnumEstadoSolicitudPropietario.RECHAZADA);
            solicitud.setMotivoRechazo(motivo.trim());
        }
        return convertir(solicitud);
    }

    private EntityUsuario bloquearCliente(String idUsuario) {
        EntityUsuario usuario = usuarios.bloquearPorId(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (!Boolean.TRUE.equals(usuario.getEstado()) || !EnumRole.CLIENTE.getCode().equals(usuario.getRol())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud requiere una cuenta de cliente activa");
        }
        return usuario;
    }

    private ResponseSolicitudPropietario convertir(EntitySolicitudPropietario solicitud) {
        return new ResponseSolicitudPropietario(solicitud.getIdUsuario(), solicitud.getRazonSocial(),
                solicitud.getRuc(), solicitud.getDireccionFiscal(), solicitud.getRepresentante(),
                solicitud.getCorreoContacto(), solicitud.getTelefonoContacto(), solicitud.getEstado(),
                solicitud.getMotivoRechazo(), solicitud.getFechaEnvio(), solicitud.getFechaRevision());
    }
}
