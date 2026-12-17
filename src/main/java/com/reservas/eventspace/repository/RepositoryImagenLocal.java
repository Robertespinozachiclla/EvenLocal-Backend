package com.reservas.eventspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservas.eventspace.entity.EntityImagenLocal;

@Repository 
public interface RepositoryImagenLocal extends JpaRepository <EntityImagenLocal, String> {

    List<EntityImagenLocal> findByIdLocalOrderByOrdenAsc(String idLocal);

    Optional<EntityImagenLocal> findFirstByIdLocalOrderByOrdenDesc(String idLocal);
}
