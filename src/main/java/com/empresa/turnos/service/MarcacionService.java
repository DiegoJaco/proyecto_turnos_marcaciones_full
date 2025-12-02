package com.empresa.turnos.service;

import com.empresa.turnos.entity.Marcacion;

import java.time.LocalDate;
import java.util.List;

public interface MarcacionService {

    /**
     * Registra una marcación para el colaborador indicado, con la fecha/hora actual.
     */
    Marcacion registrar(Long colaboradorId, Marcacion.Tipo tipo);

    /**
     * Devuelve las marcaciones del DÍA ACTUAL de un colaborador,
     * ordenadas de más reciente a más antigua (para el dashboard del colaborador).
     */
    List<Marcacion> ultimasPorColaborador(Long colaboradorId);

    /**
     * Busca marcaciones por colaborador y fecha (ambos opcionales) para el supervisor.
     */
    List<Marcacion> buscarPorFiltros(Long colaboradorId, LocalDate fecha);
}

