package com.reservas.eventspace.business;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import com.reservas.eventspace.dto.request.RequestBloqueoHorario;
import com.reservas.eventspace.dto.response.ResponseBloqueoHorario;
import com.reservas.eventspace.entity.EntityBloqueoHorario;
import com.reservas.eventspace.repository.RepositoryBloqueoHorario;
import com.reservas.eventspace.repository.RepositoryLocal;
import com.reservas.eventspace.repository.RepositoryReserva;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessBloqueoHorario {
    private final RepositoryBloqueoHorario repoBloqueoHorario;
    private final RepositoryReserva repoReserva;
    private final RepositoryLocal repoLocal;
    private final BusinessLocal businessLocal;

    public BusinessBloqueoHorario(RepositoryBloqueoHorario repoBloqueoHorario, RepositoryReserva repoReserva,
            RepositoryLocal repoLocal, BusinessLocal businessLocal) {
        this.repoBloqueoHorario = repoBloqueoHorario;
        this.repoReserva = repoReserva;
        this.repoLocal = repoLocal;
        this.businessLocal = businessLocal;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ResponseBloqueoHorario registrar(String idUsuario, RequestBloqueoHorario request) {
        businessLocal.buscarDelPropietario(idUsuario, request.getIdLocal());
        repoLocal.buscarParaReservar(request.getIdLocal());

        LocalDateTime inicio = request.getFechaInicio();
        LocalDateTime fin = request.getFechaFin();
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Lima"));

        if (!inicio.isAfter(ahora) || !fin.isAfter(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rango de fechas no es válido");
        }

        if (repoReserva.existeCruce(request.getIdLocal(), inicio, fin, BusinessReserva.ESTADOS_VIGENTES)
                || repoBloqueoHorario.existeCruce(request.getIdLocal(), inicio, fin)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El horario ya está ocupado");
        }

        EntityBloqueoHorario entity = new EntityBloqueoHorario();
        entity.setIdBloqueoHorario(UUID.randomUUID().toString());
        entity.setIdLocal(request.getIdLocal());
        entity.setFechaInicio(inicio);
        entity.setFechaFin(fin);
        entity.setMotivo(request.getMotivo());
        entity.setCreatedAt(ahora);
        entity.setUpdatedAt(ahora);

        repoBloqueoHorario.save(entity);

        return convertir(entity);
    }

    @Transactional
    public void eliminar(String idUsuario, String idBloqueoHorario) {
        EntityBloqueoHorario entity = repoBloqueoHorario.findById(idBloqueoHorario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloqueo no encontrado"));

        businessLocal.buscarDelPropietario(idUsuario, entity.getIdLocal());
        repoBloqueoHorario.delete(entity);
    }

    @Transactional(readOnly = true)
    public List<ResponseBloqueoHorario> listar(String idUsuario, String idLocal) {
        businessLocal.buscarDelPropietario(idUsuario, idLocal);
        return repoBloqueoHorario.findByIdLocal(idLocal).stream().map(this::convertir).toList();
    }

    private ResponseBloqueoHorario convertir(EntityBloqueoHorario entity) {
        ResponseBloqueoHorario response = new ResponseBloqueoHorario();
        response.setIdBloqueoHorario(entity.getIdBloqueoHorario());
        response.setIdLocal(entity.getIdLocal());
        response.setFechaInicio(entity.getFechaInicio());
        response.setFechaFin(entity.getFechaFin());
        response.setMotivo(entity.getMotivo());
        return response;
    }
}