package com.reservas.eventspace.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.reservas.eventspace.entity.EntityBloqueoHorario;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
@Transactional(readOnly = true)
public class RepositoryBloqueoHorarioCriteriaImpl implements RepositoryBloqueoHorarioCriteria {

    private final EntityManager entityManager;

    public RepositoryBloqueoHorarioCriteriaImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<EntityBloqueoHorario> findByIdLocal(String idLocal) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityBloqueoHorario> criteriaQuery = criteriaBuilder.createQuery(EntityBloqueoHorario.class);
        Root<EntityBloqueoHorario> bloqueo = criteriaQuery.from(EntityBloqueoHorario.class);
        Predicate predicate = criteriaBuilder.equal(bloqueo.get("idLocal"), idLocal);
        criteriaQuery.select(bloqueo).where(predicate);
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public boolean existeCruce(String idLocal, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> criteriaQuery = criteriaBuilder.createQuery(String.class);
        Root<EntityBloqueoHorario> bloqueo = criteriaQuery.from(EntityBloqueoHorario.class);
        Predicate sameLocal = criteriaBuilder.equal(bloqueo.get("idLocal"), idLocal);
        Predicate startsBeforeRequestedEnd =
                criteriaBuilder.lessThan(bloqueo.<LocalDateTime>get("fechaInicio"), fechaFin);
        Predicate endsAfterRequestedStart =
                criteriaBuilder.greaterThan(bloqueo.<LocalDateTime>get("fechaFin"), fechaInicio);
        Predicate overlap = criteriaBuilder.and(sameLocal, startsBeforeRequestedEnd, endsAfterRequestedStart);
        criteriaQuery.select(bloqueo.<String>get("idBloqueoHorario")).where(overlap);
        return !entityManager.createQuery(criteriaQuery).setMaxResults(1).getResultList().isEmpty();
    }
}
