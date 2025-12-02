package com.empresa.turnos.service;

import com.empresa.turnos.entity.Jornada;

import java.time.LocalDate;
import java.util.List;

public interface JornadaService {

    /**
     * Calcula y guarda la jornada de un colaborador en una fecha concreta
     * a partir de sus marcaciones (ingreso, salida, tardanza, extra…).
     */
    void generarJornada(Long colaboradorId, LocalDate fecha);

    /**
     * Alias usado desde MarcacionServiceImpl al marcar SALIDA.
     * Internamente puede llamar a generarJornada.
     */
    void cerrarSiCorresponde(Long colaboradorId, LocalDate fecha);

    /**
     * Genera registros de FALTA para los colaboradores activos
     * que no hicieron ninguna marcación en esa fecha.
     */
    void generarFaltasDelDia(LocalDate fecha);

    /**
     * Listar jornadas de un colaborador en un rango de fechas.
     * Útil para las pantallas de “Revisar jornadas”.
     */
    List<Jornada> listarPorColaboradorYFechas(Long colaboradorId, LocalDate desde, LocalDate hasta);
}






