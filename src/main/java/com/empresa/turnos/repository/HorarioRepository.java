package com.empresa.turnos.repository;

import com.empresa.turnos.entity.Horario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HorarioRepository extends JpaRepository<Horario, Long> {

    Optional<Horario> findByColaborador_IdAndDiaSemana(Long colaboradorId, String diaSemana);
}

