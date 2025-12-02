package com.empresa.turnos.repository;

import com.empresa.turnos.entity.FaltaTardanza;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FaltaTardanzaRepository extends JpaRepository<FaltaTardanza, Long> {

    // Para JornadaServiceImpl (evitar duplicar registros)
    boolean existsByColaborador_IdAndFechaAndTipo(Long colaboradorId,
                                                  LocalDate fecha,
                                                  FaltaTardanza.Tipo tipo);

    // Para FaltaTardanzaServiceImpl (pantalla de supervisor) -----------------

    // Tipo + fecha, ordenado por fecha descendente
    List<FaltaTardanza> findByTipoAndFechaOrderByFechaDesc(FaltaTardanza.Tipo tipo,
                                                            LocalDate fecha);

    // Solo tipo, ordenado por fecha descendente
    List<FaltaTardanza> findByTipoOrderByFechaDesc(FaltaTardanza.Tipo tipo);

    // Solo fecha, ordenado por fecha descendente
    List<FaltaTardanza> findByFechaOrderByFechaDesc(LocalDate fecha);

    // Todos, ordenados por fecha descendente
    List<FaltaTardanza> findAllByOrderByFechaDesc();
}


