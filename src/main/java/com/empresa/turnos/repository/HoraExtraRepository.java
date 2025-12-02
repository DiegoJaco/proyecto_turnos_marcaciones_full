package com.empresa.turnos.repository;

import com.empresa.turnos.entity.HoraExtra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HoraExtraRepository extends JpaRepository<HoraExtra, Long> {

    List<HoraExtra> findByEstado(HoraExtra.Estado estado);

    List<HoraExtra> findByFecha(LocalDate fecha);

    List<HoraExtra> findByEstadoAndFecha(HoraExtra.Estado estado, LocalDate fecha);

    // Para acumular horas extra de un mismo día aún PENDIENTES
    Optional<HoraExtra> findByColaborador_IdAndFechaAndEstado(
            Long colaboradorId,
            LocalDate fecha,
            HoraExtra.Estado estado
    );
}





