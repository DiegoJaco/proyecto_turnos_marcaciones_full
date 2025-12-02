package com.empresa.turnos.dto;

public record LoginRequest(
        String documento,
        String password
) {}
