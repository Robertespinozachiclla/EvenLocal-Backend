package com.reservas.eventspace.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.reservas.eventspace.entity.EntityLocal;
import com.reservas.eventspace.entity.EntityReserva;
import com.reservas.eventspace.entity.EntityUsuario;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

@Repository
@Transactional(readOnly = true)
public class RepositoryReservaCriteriaImpl implements RepositoryReservaCriteria {

    private final EntityManager entityManager;

    public RepositoryReservaCriteriaImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<EntityReserva> findByParentUsuario_IdUsuario(String idUsuario) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityReserva> criteriaQuery = criteriaBuilder.createQuery(EntityReserva.class);
        Root<EntityReserva> reserva = criteriaQuery.from(EntityReserva.class);
        Join<EntityReserva, EntityUsuario> usuario = reserva.join("parentUsuario", JoinType.INNER);
        criteriaQuery.select(reserva).where(criteriaBuilder.equal(usuario.get("idUsuario"), idUsuario));
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public List<EntityReserva> findByIdUsuario(String idUsuario) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityReserva> criteriaQuery = criteriaBuilder.createQuery(EntityReserva.class);
        Root<EntityReserva> reserva = criteriaQuery.from(EntityReserva.class);
        criteriaQuery.select(reserva).where(criteriaBuilder.equal(reserva.get("idUsuario"), idUsuario));
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public List<EntityReserva> findByParentLocalIdUsuario(String idUsuario) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityReserva> criteriaQuery = criteriaBuilder.createQuery(EntityReserva.class);
        Root<EntityReserva> reserva = criteriaQuery.from(EntityReserva.class);
        Join<EntityReserva, EntityLocal> local = reserva.join("parentLocal", JoinType.INNER);
        criteriaQuery.select(reserva).where(criteriaBuilder.equal(local.get("idUsuario"), idUsuario));
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public List<EntityReserva> findByEstadoAndFechaExpiracionBefore(String estado, LocalDateTime fecha) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityReserva> criteriaQuery = criteriaBuilder.createQuery(EntityReserva.class);
        Root<EntityReserva> reserva = criteriaQuery.from(EntityReserva.class);
        Predicate matchesEstado = criteriaBuilder.equal(reserva.get("estado"), estado);
        Predicate expiracionAnterior = criteriaBuilder.lessThan(reserva.<LocalDateTime>get("fechaExpiracion"), fecha);
        Predicate filters = criteriaBuilder.and(matchesEstado, expiracionAnterior);
        criteriaQuery.select(reserva).where(filters);
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public List<EntityReserva> findByEstadoAndFechaFinBefore(String estado, LocalDateTime fecha) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<EntityReserva> criteriaQuery = criteriaBuilder.createQuery(EntityReserva.class);
        Root<EntityReserva> reserva = criteriaQuery.from(EntityReserva.class);
        Predicate matchesEstado = criteriaBuilder.equal(reserva.get("estado"), estado);
        Predicate finAnterior = criteriaBuilder.lessThan(reserva.<LocalDateTime>get("fechaFin"), fecha);
        Predicate filters = criteriaBuilder.and(matchesEstado, finAnterior);
        criteriaQuery.select(reserva).where(filters);
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    @Override
    public boolean existeCruce(String idLocal, LocalDateTime fechaInicio, LocalDateTime fechaFin, List<String> estados) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> criteriaQuery = criteriaBuilder.createQuery(String.class);
        Root<EntityReserva> reserva = criteriaQuery.from(EntityReserva.class);
        Predicate matchesLocal = criteriaBuilder.equal(reserva.get("idLocal"), idLocal);
        Predicate matchesEstado = reserva.get("estado").in(estados);
        Predicate startsBeforeRequestedEnd =
                criteriaBuilder.lessThan(reserva.<LocalDateTime>get("fechaInicio"), fechaFin);
        Predicate endsAfterRequestedStart =
                criteriaBuilder.greaterThan(reserva.<LocalDateTime>get("fechaFin"), fechaInicio);
        Predicate overlap = criteriaBuilder.and(
                matchesLocal, matchesEstado, startsBeforeRequestedEnd, endsAfterRequestedStart);
        criteriaQuery.select(reserva.<String>get("idReserva")).where(overlap);
        return !entityManager.createQuery(criteriaQuery).setMaxResults(1).getResultList().isEmpty();
    }
}
