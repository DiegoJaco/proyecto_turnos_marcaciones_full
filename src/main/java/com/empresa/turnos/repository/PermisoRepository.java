package com.empresa.turnos.repository;

import com.empresa.turnos.entity.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {

    List<Permiso> findByColaborador_IdOrderByFechaInicioDesc(Long colaboradorId);

    List<Permiso> findByEstadoOrderByFechaInicioDesc(Permiso.Estado estado);

    List<Permiso> findAllByOrderByFechaInicioDesc();

    @Query("""
        SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
        FROM Permiso p
        WHERE p.colaborador.id = :colaboradorId
          AND p.estado <> :estadoRechazado
          AND p.fechaInicio <= :fechaFin
          AND p.fechaFin >= :fechaInicio
    """)
    boolean existeCruceFechas(
            @Param("colaboradorId") Long colaboradorId,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin,
            @Param("estadoRechazado") Permiso.Estado estadoRechazado
    );
}