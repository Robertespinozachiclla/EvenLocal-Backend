package com.reservas.eventspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservas.eventspace.entity.EntityServicio;

@Repository 
public interface RepositoryServicio extends JpaRepository <EntityServicio, String> {

    boolean existsByNombreIgnoreCase(String nombre);
}
