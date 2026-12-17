package com.reservas.eventspace.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.reservas.eventspace.entity.EntityReserva;

public interface RepositoryReservaCriteria {

    List<EntityReserva> findByParentUsuario_IdUsuario(String idUsuario);

    List<EntityReserva> findByIdUsuario(String idUsuario);

    List<EntityReserva> findByParentLocalIdUsuario(String idUsuario);

    List<EntityReserva> findByEstadoAndFechaExpiracionBefore(String estado, LocalDateTime fecha);

    List<EntityReserva> findByEstadoAndFechaFinBefore(String estado, LocalDateTime fecha);

    boolean existeCruce(String idLocal, LocalDateTime fechaInicio, LocalDateTime fechaFin, List<String> estados);
}
