package com.reservas.eventspace.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.reservas.eventspace.dto.response.HorarioOcupado;
import com.reservas.eventspace.entity.EntityReserva;

public interface RepositoryReserva extends JpaRepository<EntityReserva, String>, RepositoryReservaCriteria {
    @Query("""
            select new com.reservas.eventspace.dto.response.HorarioOcupado(r.fechaInicio, r.fechaFin)
            from EntityReserva r where r.idLocal = :idLocal and r.estado in :estados
            and r.fechaInicio < :fin and r.fechaFin > :inicio
            """)
    List<HorarioOcupado> listarHorariosOcupados(@Param("idLocal") String idLocal,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin,
            @Param("estados") List<String> estados);
}
