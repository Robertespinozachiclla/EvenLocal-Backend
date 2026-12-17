package com.reservas.eventspace.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.reservas.eventspace.entity.EntityUsuario;

@Repository 
public interface RepositoryUsuario extends JpaRepository<EntityUsuario, String> {
    Optional<EntityUsuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
    boolean existsByRol(String rol);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from EntityUsuario u where u.idUsuario = :id")
    Optional<EntityUsuario> bloquearPorId(@Param("id") String id);
}
