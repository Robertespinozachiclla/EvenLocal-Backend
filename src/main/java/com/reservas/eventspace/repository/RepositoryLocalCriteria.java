package com.reservas.eventspace.repository;

import java.util.List;
import java.util.Optional;

import com.reservas.eventspace.entity.EntityLocal;

public interface RepositoryLocalCriteria {

    List<EntityLocal> findByEstado(String estado);

    List<EntityLocal> findByIdUsuario(String idUsuario);

    Optional<EntityLocal> buscarParaReservar(String idLocal);
}
