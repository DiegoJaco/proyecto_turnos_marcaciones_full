package com.empresa.turnos.repository;

import com.empresa.turnos.entity.Marcacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MarcacionRepository extends JpaRepository<Marcacion, Long> {

    // Últimas 10 marcaciones de un colaborador (dashboard colaborador)
    List<Marcacion> findTop10ByColaborador_IdOrderByFechaHoraDesc(Long colaboradorId);

    // Último INICIO_REFRIGERIO (para validar FIN_REFRIGERIO)
    Optional<Marcacion> findTopByColaborador_IdAndTipoOrderByFechaHoraDesc(
            Long colaboradorId,
            Marcacion.Tipo tipo
    );

    // Primer INGRESO del día (para validar SALIDA)
    Optional<Marcacion> findTopByColaborador_IdAndTipoAndFechaHoraBetweenOrderByFechaHoraAsc(
            Long colaboradorId,
            Marcacion.Tipo tipo,
            LocalDateTime desde,
            LocalDateTime hasta
    );

    // NO permitir repetir el mismo tipo de marcación en el mismo día
    boolean existsByColaborador_IdAndTipoAndFechaHoraBetween(
            Long colaboradorId,
            Marcacion.Tipo tipo,
            LocalDateTime desde,
            LocalDateTime hasta
    );

    // Marcaciones de un colaborador en un rango de tiempo (orden cronológico)
    // Usado en generarJornada()
    List<Marcacion> findByColaborador_IdAndFechaHoraBetweenOrderByFechaHoraAsc(
            Long colaboradorId,
            LocalDateTime desde,
            LocalDateTime hasta
    );

    // Saber si el colaborador tiene alguna marcación en ese rango
    // Usado en generarFaltasDelDia()
    boolean existsByColaborador_IdAndFechaHoraBetween(
            Long colaboradorId,
            LocalDateTime desde,
            LocalDateTime hasta
    );

    // Todas las marcaciones de todos los colaboradores en un rango,
    // para el filtro del supervisor
    List<Marcacion> findByFechaHoraBetweenOrderByFechaHoraAsc(
            LocalDateTime desde,
            LocalDateTime hasta
    );
    
    List<Marcacion> findByFechaHoraBetweenOrderByFechaHora(
            LocalDateTime desde,
            LocalDateTime hasta
    );
}
