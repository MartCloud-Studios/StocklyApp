package com.stockly.stocklybackend.acceso.controller;

import com.stockly.stocklybackend.acceso.dto.AgregarUsuarioRequest;
import com.stockly.stocklybackend.acceso.dto.CambiarRolRequest;
import com.stockly.stocklybackend.acceso.dto.UsuarioNegocioResponse;
import com.stockly.stocklybackend.acceso.security.AuthenticatedUser;
import com.stockly.stocklybackend.acceso.service.UsuarioNegocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/negocios/{negocioId}/usuarios")
@RequiredArgsConstructor
public class UsuarioNegocioController {

    private final UsuarioNegocioService service;

    @GetMapping
    public List<UsuarioNegocioResponse> listar(@PathVariable Long negocioId,
                                               @AuthenticationPrincipal AuthenticatedUser usuario) {
        return service.listar(negocioId, usuario.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioNegocioResponse agregar(@PathVariable Long negocioId,
                                          @AuthenticationPrincipal AuthenticatedUser usuario,
                                          @Valid @RequestBody AgregarUsuarioRequest req) {
        return service.agregar(negocioId, usuario.id(), req);
    }

    @PutMapping("/{usuarioId}/rol")
    public UsuarioNegocioResponse cambiarRol(@PathVariable Long negocioId,
                                             @PathVariable Long usuarioId,
                                             @AuthenticationPrincipal AuthenticatedUser usuario,
                                             @Valid @RequestBody CambiarRolRequest req) {
        return service.cambiarRol(negocioId, usuario.id(), usuarioId, req.rol());
    }

    @PatchMapping("/{usuarioId}/desactivar")
    public UsuarioNegocioResponse desactivar(@PathVariable Long negocioId,
                                             @PathVariable Long usuarioId,
                                             @AuthenticationPrincipal AuthenticatedUser usuario) {
        return service.desactivar(negocioId, usuario.id(), usuarioId);
    }
}