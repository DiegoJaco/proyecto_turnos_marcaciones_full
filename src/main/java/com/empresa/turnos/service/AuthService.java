package com.empresa.turnos.service;

import com.empresa.turnos.dto.LoginRequest;
import com.empresa.turnos.dto.LoginResponse;

public interface AuthService {
    LoginResponse loginPorDocumento(LoginRequest request);
}


