package com.reservas.eventspace.business;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import com.reservas.eventspace.dto.request.RequestServicio;
import com.reservas.eventspace.dto.response.ResponseServicio;
import com.reservas.eventspace.entity.EntityServicio;
import com.reservas.eventspace.repository.RepositoryServicio;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessServicio {
    private final RepositoryServicio repoServicio;

    public BusinessServicio(RepositoryServicio repoServicio) {
        this.repoServicio = repoServicio;
    }

    /** Solo el administrador agrega servicios a la lista general. */
    @Transactional
    public ResponseServicio registrar(RequestServicio request) {
        String nombre = request.getNombre().trim();

        if (repoServicio.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El servicio ya existe");
        }

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Lima"));

        EntityServicio entity = new EntityServicio();
        entity.setIdServicio(UUID.randomUUID().toString());
        entity.setNombre(nombre);
        entity.setDescripcion(request.getDescripcion());
        entity.setFicha(request.getFicha());
        entity.setCreatedAt(ahora);
        entity.setUpdatedAt(ahora);

        repoServicio.save(entity);

        return convertir(entity);
    }

    @Transactional
    public ResponseServicio actualizar(String idServicio, RequestServicio request) {
        EntityServicio entity = repoServicio.findById(idServicio)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
        String nombre = request.getNombre().trim();

        if (!entity.getNombre().equalsIgnoreCase(nombre) && repoServicio.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El servicio ya existe");
        }

        entity.setNombre(nombre);
        entity.setDescripcion(request.getDescripcion());
        if (request.getFicha() != null) {
            entity.setFicha(request.getFicha());
        }
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("America/Lima")));

        repoServicio.save(entity);

        return convertir(entity);
    }

    @Transactional(readOnly = true)
    public List<ResponseServicio> listar() {
        return repoServicio.findAll().stream().map(this::convertir).toList();
    }

    ResponseServicio convertir(EntityServicio entity) {
        ResponseServicio response = new ResponseServicio();
        response.setIdServicio(entity.getIdServicio());
        response.setNombre(entity.getNombre());
        response.setDescripcion(entity.getDescripcion());
        response.setFicha(entity.getFicha());
        return response;
    }
}
