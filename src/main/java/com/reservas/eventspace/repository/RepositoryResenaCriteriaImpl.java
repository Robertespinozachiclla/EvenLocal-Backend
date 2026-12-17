package com.reservas.eventspace.repository;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.reservas.eventspace.entity.EntityReserva;
import com.reservas.eventspace.entity.EntityResena;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
@Transactional(readOnly = true)
public class RepositoryResenaCriteriaImpl implements RepositoryResenaCriteria {

    private final EntityManager entityManager;

    public RepositoryResenaCriteriaImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public boolean existsByIdReserva(String idReserva) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> criteriaQuery = criteriaBuilder.createQuery(String.class);
        Root<EntityResena> resena = criteriaQuery.from(EntityResena.class);
        criteriaQuery.select(resena.<String>get("idResena"))
                .where(criteriaBuilder.equal(resena.get("idReserva"), idReserva));
        return !entityManager.createQuery(criteriaQuery).setMaxResults(1).getResultList().isEmpty();
    }

    @Override
    public List<EntityResena> findByParentReservaIdLocalAndVisibleTrue(String idLocal) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityResena> criteriaQuery = criteriaBuilder.createQuery(EntityResena.class);
        Root<EntityResena> resena = criteriaQuery.from(EntityResena.class);
        Join<EntityResena, EntityReserva> reserva = resena.join("parentReserva", JoinType.INNER);
        Predicate matchesLocal = criteriaBuilder.equal(reserva.get("idLocal"), idLocal);
        Predicate isVisible = criteriaBuilder.isTrue(resena.<Boolean>get("visible"));
        Predicate filters = criteriaBuilder.and(matchesLocal, isVisible);
        criteriaQuery.select(resena).where(filters);
        return entityManager.createQuery(criteriaQuery).getResultList();
    }
}
