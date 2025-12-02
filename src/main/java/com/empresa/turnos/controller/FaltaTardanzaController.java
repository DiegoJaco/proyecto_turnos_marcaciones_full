package com.empresa.turnos.controller;

import com.empresa.turnos.entity.FaltaTardanza;
import com.empresa.turnos.service.FaltaTardanzaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/faltas-tardanzas")
public class FaltaTardanzaController {

    private final FaltaTardanzaService faltaTardanzaService;

    public FaltaTardanzaController(FaltaTardanzaService faltaTardanzaService) {
        this.faltaTardanzaService = faltaTardanzaService;
    }

    @GetMapping
    public List<FaltaTardanza> listar(
            @RequestParam(required = false) FaltaTardanza.Tipo tipo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        return faltaTardanzaService.listar(tipo, fecha);
    }

    @PutMapping("/{id}/observacion")
    public FaltaTardanza actualizarObservacion(
            @PathVariable Long id,
            @RequestBody ObservacionDTO dto
    ) {
        return faltaTardanzaService.actualizarObservacion(id, dto.getObservacion());
    }

    // DTO simple para el body del PUT
    public static class ObservacionDTO {
        private String observacion;

        public String getObservacion() { return observacion; }
        public void setObservacion(String observacion) { this.observacion = observacion; }
    }
}



