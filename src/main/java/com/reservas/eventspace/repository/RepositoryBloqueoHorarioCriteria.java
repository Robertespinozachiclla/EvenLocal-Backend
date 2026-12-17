package com.reservas.eventspace.repository;

import java.time.LocalDateTime;
import java.util.List;

import com.reservas.eventspace.entity.EntityBloqueoHorario;

public interface RepositoryBloqueoHorarioCriteria {

    List<EntityBloqueoHorario> findByIdLocal(String idLocal);

    boolean existeCruce(String idLocal, LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
