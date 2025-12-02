package com.empresa.turnos.controller;

import com.empresa.turnos.entity.HoraExtra;
import com.empresa.turnos.service.HoraExtraService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/horas-extras")   // <--- ruta que usa el FRONT
public class HoraExtraController {

    private final HoraExtraService horaExtraService;

    public HoraExtraController(HoraExtraService horaExtraService) {
        this.horaExtraService = horaExtraService;
    }

    /**
     * Listar horas extra:
     *  GET /api/horas-extras
     *  GET /api/horas-extras?estado=PENDIENTE
     *  GET /api/horas-extras?fecha=2025-11-06
     *  GET /api/horas-extras?estado=PENDIENTE&fecha=2025-11-06
     */
    @GetMapping
    public List<HoraExtra> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        HoraExtra.Estado estadoEnum = null;

        // Si viene "TODOS" desde el front, no filtramos por estado
        if (estado != null && !estado.isBlank()
                && !estado.equalsIgnoreCase("TODOS")) {
            estadoEnum = HoraExtra.Estado.valueOf(estado.toUpperCase());
        }

        return horaExtraService.listar(estadoEnum, fecha);
    }

    /**
     * Aprobar horas extra.
     * Front: PUT /api/horas-extras/{id}/aprobar?supervisorId=2
     * Body opcional:
     * {
     *   "minutosAprobados": 90,
     *   "motivo": "Autorizo sólo 1.5h"
     * }
     */
    @PutMapping("/{id}/aprobar")
    public HoraExtra aprobar(
            @PathVariable Long id,
            @RequestParam Long supervisorId,
            @RequestBody(required = false) Map<String, Object> body) {

        int minutosAprobados = 0;   // si viene 0, el service puede usar minutos_detectados
        String motivo = "";

        if (body != null) {
            Object v = body.get("minutosAprobados");
            if (v instanceof Number n) {
                minutosAprobados = n.intValue();
            }
            Object mot = body.get("motivo");
            if (mot instanceof String s) {
                motivo = s;
            }
        }

        return horaExtraService.aprobar(id, minutosAprobados, motivo, supervisorId);
    }

    /**
     * Rechazar horas extra.
     * Front: PUT /api/horas-extras/{id}/rechazar?supervisorId=2
     * Body:
     * {
     *   "motivo": "No estaba autorizado"
     * }
     */
    @PutMapping("/{id}/rechazar")
    public HoraExtra rechazar(
            @PathVariable Long id,
            @RequestParam Long supervisorId,
            @RequestBody(required = false) Map<String, String> body) {

        String motivo = "";
        if (body != null && body.get("motivo") != null) {
            motivo = body.get("motivo");
        }

        return horaExtraService.rechazar(id, motivo, supervisorId);
    }
}





