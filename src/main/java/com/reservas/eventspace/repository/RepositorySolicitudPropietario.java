package com.reservas.eventspace.repository;

import java.util.List;

import com.reservas.eventspace.entity.EntitySolicitudPropietario;
import com.reservas.eventspace.staticdata.EnumEstadoSolicitudPropietario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorySolicitudPropietario extends JpaRepository<EntitySolicitudPropietario, String> {
    List<EntitySolicitudPropietario> findByEstadoOrderByFechaEnvioAsc(EnumEstadoSolicitudPropietario estado);
}
