package com.empresa.turnos.service.impl;

import com.empresa.turnos.dto.LoginRequest;
import com.empresa.turnos.dto.LoginResponse;
import com.empresa.turnos.repository.ColaboradorRepository;
import com.empresa.turnos.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {

    private final ColaboradorRepository repo;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(ColaboradorRepository repo,
                           PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponse loginPorDocumento(LoginRequest req) {
        var col = repo
                .findByDocumentoAndActivoTrue(req.documento())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "DNI o contraseña incorrectos"));

        if (!Boolean.TRUE.equals(col.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Colaborador inactivo");
        }

        String raw = req.password();            // lo que viene del login
        String stored = col.getPassword();      // lo que está en BD

        if (stored == null || stored.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Usuario sin contraseña configurada");
        }

        boolean ok = false;

        // CASO NORMAL: contraseña ya cifrada con BCrypt
        if (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$")) {
            ok = passwordEncoder.matches(raw, stored);
        } else {
            // CASO LEGADO: contraseña antigua en texto plano
            ok = raw.equals(stored);

            // Si coincide, aprovechamos y la migramos a BCrypt
            if (ok) {
                col.setPassword(passwordEncoder.encode(raw));
                repo.save(col);
            }
        }

        if (!ok) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "DNI o contraseña incorrectos");
        }

        return new LoginResponse(
                col.getId(),
                col.getNombres(),
                col.getApellidos(),
                col.getDocumento(),
                col.getRol().name(),
                col.getActivo()
        );
    }
}

