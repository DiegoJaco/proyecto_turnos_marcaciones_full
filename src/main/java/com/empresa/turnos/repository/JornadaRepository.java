package com.empresa.turnos.repository;

import com.empresa.turnos.entity.Jornada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JornadaRepository extends JpaRepository<Jornada, Long> {

    // Para obtener/crear una jornada concreta
    Optional<Jornada> findByColaborador_IdAndFecha(Long colaboradorId, LocalDate fecha);

    // Para saber si ya existe jornada en esa fecha
    boolean existsByColaborador_IdAndFecha(Long colaboradorId, LocalDate fecha);

    // Usado por JornadaController (error de compilación)
    List<Jornada> findByColaborador_IdOrderByFechaDesc(Long colaboradorId);

    // Para filtros por rango de fechas (colaborador / supervisor)
    List<Jornada> findByColaborador_IdAndFechaBetweenOrderByFechaDesc(
            Long colaboradorId,
            LocalDate desde,
            LocalDate hasta
    );
}



