package com.reservas.eventspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.reservas.eventspace.entity.EntityLocal;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

@Repository
@Transactional(readOnly = true)
public class RepositoryLocalCriteriaImpl implements RepositoryLocalCriteria {

    private final EntityManager entityManager;

    public RepositoryLocalCriteriaImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<EntityLocal> findByEstado(String estado) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityLocal> criteriaQuery = criteriaBuilder.createQuery(EntityLocal.class);
        Root<EntityLocal> local = criteriaQuery.from(EntityLocal.class);
        criteriaQuery.select(local).where(criteriaBuilder.equal(local.get("estado"), estado));
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public List<EntityLocal> findByIdUsuario(String idUsuario) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityLocal> criteriaQuery = criteriaBuilder.createQuery(EntityLocal.class);
        Root<EntityLocal> local = criteriaQuery.from(EntityLocal.class);
        criteriaQuery.select(local).where(criteriaBuilder.equal(local.get("idUsuario"), idUsuario));
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    @Transactional
    public Optional<EntityLocal> buscarParaReservar(String idLocal) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityLocal> criteriaQuery = criteriaBuilder.createQuery(EntityLocal.class);
        Root<EntityLocal> local = criteriaQuery.from(EntityLocal.class);
        criteriaQuery.select(local).where(criteriaBuilder.equal(local.get("idLocal"), idLocal));
        List<EntityLocal> result = entityManager.createQuery(criteriaQuery)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        return result.stream().findFirst();
    }
}
