// src/main/java/com/empresa/turnos/dto/AuthResponse.java
package com.empresa.turnos.dto;

import java.util.Map;

public record AuthResponse(String status, Map<String, Object> payload) {}

