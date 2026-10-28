package com.stockly.stocklybackend.acceso.controller;

import com.stockly.stocklybackend.acceso.dto.LoginRequest;
import com.stockly.stocklybackend.acceso.dto.LoginResponse;
import com.stockly.stocklybackend.acceso.dto.RegistroRequest;
import com.stockly.stocklybackend.acceso.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse registro(@Valid @RequestBody RegistroRequest req) {
        return authService.registrar(req);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }
}
