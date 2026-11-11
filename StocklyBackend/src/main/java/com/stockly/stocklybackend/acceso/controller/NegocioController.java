package com.stockly.stocklybackend.acceso.controller;

import com.stockly.stocklybackend.acceso.dto.NegocioRequest;
import com.stockly.stocklybackend.acceso.dto.NegocioResumen;
import com.stockly.stocklybackend.acceso.security.AuthenticatedUser;
import com.stockly.stocklybackend.acceso.service.NegocioService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/negocios")
@RequiredArgsConstructor
public class NegocioController {
    private final NegocioService negocioService;

    @Operation(summary = "Crear negocio", tags = "Negocios")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NegocioResumen crear(@AuthenticationPrincipal AuthenticatedUser usuario,
                                @Valid @RequestBody NegocioRequest req) {
        return negocioService.crear(usuario.id(), req);
    }
}
