package com.reservas.eventspace.business;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import com.reservas.eventspace.dto.request.RequestResena;
import com.reservas.eventspace.dto.response.ResponseResena;
import com.reservas.eventspace.entity.EntityResena;
import com.reservas.eventspace.entity.EntityReserva;
import com.reservas.eventspace.repository.RepositoryResena;
import com.reservas.eventspace.staticdata.EnumEstadoReserva;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessResena {
    private static final ZoneId ZONA_LOCAL = ZoneId.of("America/Lima");

    private final RepositoryResena repoResena;
    private final BusinessReserva businessReserva;

    public BusinessResena(RepositoryResena repoResena, BusinessReserva businessReserva) {
        this.repoResena = repoResena;
        this.businessReserva = businessReserva;
    }

    @Transactional
    public ResponseResena registrar(String idUsuario, RequestResena request) {
        EntityReserva reserva = businessReserva.buscar(request.getIdReserva());

        if (!reserva.getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La reserva no le pertenece");
        }
        if (!EnumEstadoReserva.COMPLETADA.name().equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo puede opinar después del evento");
        }
        if (repoResena.existsByIdReserva(reserva.getIdReserva())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La reserva ya tiene una reseña");
        }

        LocalDateTime ahora = LocalDateTime.now(ZONA_LOCAL);

        EntityResena entity = new EntityResena();
        entity.setIdResena(UUID.randomUUID().toString());
        entity.setIdReserva(reserva.getIdReserva());
        entity.setCalificacion(request.getCalificacion());
        entity.setComentario(request.getComentario());
        entity.setVisible(true);
        entity.setFechaCreacion(ahora);
        entity.setFechaActualizacion(ahora);

        repoResena.save(entity);

        return convertir(entity);
    }

    /** Propietario del local reseñado. */
    @Transactional
    public ResponseResena responder(String idPropietario, String idResena, String respuesta) {
        EntityResena entity = buscar(idResena);
        EntityReserva reserva = businessReserva.buscar(entity.getIdReserva());

        if (!businessReserva.buscarLocal(reserva.getIdLocal()).getIdUsuario().equals(idPropietario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La reseña no es de su local");
        }
        if (respuesta == null || respuesta.isBlank() || respuesta.length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escriba una respuesta de hasta 1000 caracteres");
        }

        entity.setRespuesta(respuesta.trim());
        entity.setFechaActualizacion(LocalDateTime.now(ZONA_LOCAL));
        repoResena.save(entity);

        return convertir(entity);
    }

    /** Administrador: oculta o vuelve a mostrar una reseña. */
    @Transactional
    public ResponseResena cambiarVisibilidad(String idResena, boolean visible) {
        EntityResena entity = buscar(idResena);
        entity.setVisible(visible);
        entity.setFechaActualizacion(LocalDateTime.now(ZONA_LOCAL));
        repoResena.save(entity);
        return convertir(entity);
    }

    @Transactional(readOnly = true)
    public List<ResponseResena> listarPorLocal(String idLocal) {
        return repoResena.findByParentReservaIdLocalAndVisibleTrue(idLocal).stream().map(this::convertir).toList();
    }

    private EntityResena buscar(String idResena) {
        return repoResena.findById(idResena)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
    }

    private ResponseResena convertir(EntityResena entity) {
        ResponseResena response = new ResponseResena();
        response.setIdResena(entity.getIdResena());
        response.setIdReserva(entity.getIdReserva());
        response.setCalificacion(entity.getCalificacion());
        response.setComentario(entity.getComentario());
        response.setRespuesta(entity.getRespuesta());
        response.setVisible(entity.getVisible());
        return response;
    }
}