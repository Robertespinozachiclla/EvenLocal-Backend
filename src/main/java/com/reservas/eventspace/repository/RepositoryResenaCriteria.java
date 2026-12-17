package com.reservas.eventspace.repository;

import java.util.List;

import com.reservas.eventspace.entity.EntityResena;

public interface RepositoryResenaCriteria {

    boolean existsByIdReserva(String idReserva);

    List<EntityResena> findByParentReservaIdLocalAndVisibleTrue(String idLocal);
}
