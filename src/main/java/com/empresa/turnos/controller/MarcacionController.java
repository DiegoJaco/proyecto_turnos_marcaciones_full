package com.empresa.turnos.controller;

import com.empresa.turnos.dto.MarcacionRequestDTO;
import com.empresa.turnos.entity.Marcacion;
import com.empresa.turnos.service.MarcacionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/marcaciones")
public class MarcacionController {

    private final MarcacionService marcacionService;

    public MarcacionController(MarcacionService marcacionService) {
        this.marcacionService = marcacionService;
    }

    // 🔹 NUEVO: listado para el supervisor con filtros
    @GetMapping
    public List<Marcacion> listarPorFiltros(
            @RequestParam(required = false) Long colaboradorId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        return marcacionService.buscarPorFiltros(colaboradorId, fecha);
    }

    @PostMapping
    public Marcacion registrar(@Valid @RequestBody MarcacionRequestDTO dto) {
        return marcacionService.registrar(dto.getColaboradorId(), dto.getTipo());
    }

    @GetMapping("/colaborador/{id}")
    public List<Marcacion> listarHoyPorColaborador(@PathVariable Long id) {
        return marcacionService.ultimasPorColaborador(id);
    }
}