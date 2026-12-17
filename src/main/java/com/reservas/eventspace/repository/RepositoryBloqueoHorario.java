package com.reservas.eventspace.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.reservas.eventspace.dto.response.HorarioOcupado;
import com.reservas.eventspace.entity.EntityBloqueoHorario;

public interface RepositoryBloqueoHorario extends JpaRepository<EntityBloqueoHorario, String>,
        RepositoryBloqueoHorarioCriteria {
    @Query("""
            select new com.reservas.eventspace.dto.response.HorarioOcupado(b.fechaInicio, b.fechaFin)
            from EntityBloqueoHorario b where b.idLocal = :idLocal
            and b.fechaInicio < :fin and b.fechaFin > :inicio
            """)
    List<HorarioOcupado> listarHorariosOcupados(@Param("idLocal") String idLocal,
            @Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}
