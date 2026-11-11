package com.stockly.stocklybackend.acceso.controller;

import com.stockly.stocklybackend.acceso.dto.LoginRequest;
import com.stockly.stocklybackend.acceso.dto.LoginResponse;
import com.stockly.stocklybackend.acceso.dto.RegistroRequest;
import com.stockly.stocklybackend.acceso.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "Registrar usuario", tags = "Autenticación")
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse registro(@Valid @RequestBody RegistroRequest req) {
        return authService.registrar(req);
    }

    @Operation(summary = "Iniciar sesión", tags = "Autenticación")
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }
}
