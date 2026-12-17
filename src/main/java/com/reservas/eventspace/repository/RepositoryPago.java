package com.reservas.eventspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservas.eventspace.entity.EntityPago;

@Repository 
public interface RepositoryPago extends JpaRepository <EntityPago, String> {

    List<EntityPago> findByIdReserva(String idReserva);
    List<EntityPago> findByEstado(String estado);
    boolean existsByIdReservaAndEstado(String idReserva, String estado);
    boolean existsByReferenciaTransaccion(String referenciaTransaccion);
}
