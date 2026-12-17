package com.reservas.eventspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservas.eventspace.entity.EntityLocalServicio;

@Repository 
public interface RepositoryLocalServicio extends JpaRepository <EntityLocalServicio, String> {
    List<EntityLocalServicio> findByIdLocal(String idLocal);

    boolean existsByIdLocalAndIdServicio(String idLocal, String idServicio);

}
