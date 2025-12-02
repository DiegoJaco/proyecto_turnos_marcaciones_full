package com.empresa.turnos.controller;

import com.empresa.turnos.dto.LoginRequest;
import com.empresa.turnos.dto.LoginResponse;
import com.empresa.turnos.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req){
        return ResponseEntity.ok(authService.loginPorDocumento(req));
    }
}