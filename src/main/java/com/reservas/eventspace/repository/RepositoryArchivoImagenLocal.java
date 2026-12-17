package com.reservas.eventspace.repository;

import com.reservas.eventspace.entity.EntityArchivoImagenLocal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryArchivoImagenLocal extends JpaRepository<EntityArchivoImagenLocal, String> {
}
