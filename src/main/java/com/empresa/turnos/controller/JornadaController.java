package com.empresa.turnos.controller;

import com.empresa.turnos.entity.Jornada;
import com.empresa.turnos.repository.JornadaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jornadas")
public class JornadaController {

    private final JornadaRepository jornadaRepository;

    public JornadaController(JornadaRepository jornadaRepository) {
        this.jornadaRepository = jornadaRepository;
    }

    // Jornadas de un colaborador (por ejemplo para “Mis jornadas”)
    @GetMapping("/colaborador/{colaboradorId}")
    public List<Jornada> listarPorColaborador(@PathVariable Long colaboradorId) {
        return jornadaRepository.findByColaborador_IdOrderByFechaDesc(colaboradorId);
    }
}

