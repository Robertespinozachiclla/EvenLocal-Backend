package com.reservas.eventspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservas.eventspace.entity.EntityResena;

@Repository 
public interface RepositoryResena extends JpaRepository<EntityResena, String>, RepositoryResenaCriteria {
}
