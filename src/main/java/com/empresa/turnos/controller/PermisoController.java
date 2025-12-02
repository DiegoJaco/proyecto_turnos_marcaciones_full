package com.empresa.turnos.controller;

import com.empresa.turnos.dto.PermisoRequestDTO;
import com.empresa.turnos.dto.PermisoDecisionDTO;
import com.empresa.turnos.entity.Permiso;
import com.empresa.turnos.service.PermisoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permisos")
public class PermisoController {

    private final PermisoService permisoService;

    public PermisoController(PermisoService permisoService) {
        this.permisoService = permisoService;
    }

    // === Colaborador: crear permiso ===
    @PostMapping
    public Permiso crear(@Valid @RequestBody PermisoRequestDTO dto) {
        return permisoService.crear(dto);
    }

    // === Colaborador: ver sus permisos ===
    @GetMapping("/colaborador/{idColab}")
    public List<Permiso> listarPorColaborador(@PathVariable Long idColab) {
        return permisoService.listarPorColaborador(idColab);
    }

    // === Supervisor: listar por estado o todos ===
    @GetMapping
    public List<Permiso> listarPorEstado(
            @RequestParam(name = "estado", required = false) String estado
    ) {
        if (estado == null || estado.isBlank()
                || "TODOS".equalsIgnoreCase(estado)) {
            return permisoService.listarTodos();
        }

        Permiso.Estado e = Permiso.Estado.valueOf(estado.toUpperCase());
        return permisoService.listarPorEstado(e);
    }

    // === Supervisor: aprobar permiso ===
    @PutMapping("/{id}/aprobar")
    public Permiso aprobar(@PathVariable Long id,
                           @RequestBody(required = false) PermisoDecisionDTO dto) {
        Long supervisorId = dto != null ? dto.getSupervisorId() : null;
        return permisoService.aprobar(id, supervisorId);
    }

    // === Supervisor: rechazar permiso ===
    @PutMapping("/{id}/rechazar")
    public Permiso rechazar(@PathVariable Long id,
                            @RequestBody PermisoDecisionDTO dto) {
        Long supervisorId = dto.getSupervisorId();
        String motivo = dto.getMotivo();
        return permisoService.rechazar(id, supervisorId, motivo);
    }
}





