package com.reservas.eventspace.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.reservas.eventspace.entity.EntityLocal;

@Repository 
public interface RepositoryLocal extends JpaRepository<EntityLocal, String>, RepositoryLocalCriteria {
    interface Popularidad {
        EntityLocal getLocal();
        long getReservas();
    }

    @Query("""
            select l as local, count(r) as reservas
            from EntityReserva r join r.parentLocal l
            where l.estado = :activo and r.estado in :estados
            group by l order by count(r) desc, l.nombre asc, l.idLocal asc
            """)
    List<Popularidad> listarMasReservados(@Param("activo") String activo, @Param("estados") List<String> estados,
            Pageable limite);
}
