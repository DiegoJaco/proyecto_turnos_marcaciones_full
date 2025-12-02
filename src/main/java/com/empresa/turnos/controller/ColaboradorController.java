package com.empresa.turnos.controller;

import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.repository.ColaboradorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/colaboradores")
@Tag(name = "Colaboradores", description = "Gestión de colaboradores")
public class ColaboradorController {

    private final ColaboradorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public ColaboradorController(ColaboradorRepository repository,
                                 PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // ========= DTOs internos para las peticiones =========

    public record EstadoRequest(Boolean activo) {}
    public record PasswordChangeRequest(String password) {}

    // ========= ENDPOINTS =========

    @GetMapping
    @Operation(summary = "Listar colaboradores")
    public List<Colaborador> listar() {
        return repository.findAll();
    }

    @PostMapping
    @Operation(summary = "Crear colaborador (con contraseña)")
    public Colaborador crear(@RequestBody Colaborador c) {

        // Validaciones básicas
        if (c.getDocumento() == null || c.getDocumento().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento es obligatorio");
        }
        if (c.getPassword() == null || c.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }
        if (c.getPassword().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres");
        }

        // Activar por defecto si viene nulo
        if (c.getActivo() == null) {
            c.setActivo(true);
        }

        // Encriptar contraseña antes de guardar
        c.setPassword(passwordEncoder.encode(c.getPassword()));

        return repository.save(c);
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado ACTIVO / INACTIVO")
    public Colaborador cambiarEstado(@PathVariable Long id,
                                     @RequestBody EstadoRequest request) {
        Colaborador col = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Colaborador no encontrado"));

        boolean nuevoEstado = Boolean.TRUE.equals(request.activo());
        col.setActivo(nuevoEstado);

        return repository.save(col);
    }

    @PutMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cambiar contraseña de un colaborador")
    public void cambiarPassword(@PathVariable Long id,
                                @RequestBody PasswordChangeRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña no puede estar vacía");
        }
        if (request.password().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres");
        }

        Colaborador col = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Colaborador no encontrado"));

        col.setPassword(passwordEncoder.encode(request.password()));
        repository.save(col);
    }
}