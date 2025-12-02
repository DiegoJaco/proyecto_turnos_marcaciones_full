package com.empresa.turnos.service;

import com.empresa.turnos.entity.HoraExtra;

import java.time.LocalDate;
import java.util.List;

public interface HoraExtraService {

    /**
     * Listar horas extra filtrando por estado y/o fecha.
     * Si ambos son null -> devuelve todo.
     */
    List<HoraExtra> listar(HoraExtra.Estado estado, LocalDate fecha);

    /**
     * Aprobar horas extra.
     *
     * @param id               id de la hora extra
     * @param minutosAprobados minutos aprobados (si 0 -> usar detectados)
     * @param motivo           comentario opcional
     * @param supervisorId     id del supervisor que aprueba
     */
    HoraExtra aprobar(Long id, int minutosAprobados, String motivo, Long supervisorId);

    /**
     * Rechazar horas extra.
     *
     * @param id           id de la hora extra
     * @param motivo       motivo del rechazo
     * @param supervisorId id del supervisor que rechaza
     */
    HoraExtra rechazar(Long id, String motivo, Long supervisorId);

    /**
     * Detecta o acumula horas extra para un colaborador en una fecha.
     * Se llama desde JornadaService sólo si los minutos_extra > 15.
     */
    void detectarOAumentar(Long colaboradorId, LocalDate fecha, int minutosDetectados);
}



