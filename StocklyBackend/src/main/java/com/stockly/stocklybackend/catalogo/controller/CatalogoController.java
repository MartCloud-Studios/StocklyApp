package com.stockly.stocklybackend.catalogo.controller;

import com.stockly.stocklybackend.acceso.security.AuthenticatedUser;
import com.stockly.stocklybackend.catalogo.dto.ActualizarProductoRequest;
import com.stockly.stocklybackend.catalogo.dto.CategoriaRequest;
import com.stockly.stocklybackend.catalogo.dto.CategoriaResponse;
import com.stockly.stocklybackend.catalogo.dto.CrearProductoRequest;
import com.stockly.stocklybackend.catalogo.dto.ProductoResponse;
import com.stockly.stocklybackend.catalogo.dto.UnidadMedidaRequest;
import com.stockly.stocklybackend.catalogo.dto.UnidadMedidaResponse;
import com.stockly.stocklybackend.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/negocios/{negocioId}/catalogo")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CatalogoController {
    private final CatalogoService catalogoService;

    @Operation(summary = "Listar categorías", tags = "Categorías")
    @GetMapping("/categorias")
    public List<CategoriaResponse> listarCategorias(
            @PathVariable Long negocioId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.listarCategorias(negocioId, usuario.id());
    }

    @Operation(
            summary = "Crear categoría",
            tags = "Categorías",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "Bebidas"
                                    }
                                    """))))
    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crearCategoria(
            @PathVariable Long negocioId,
            @AuthenticationPrincipal AuthenticatedUser usuario,
            @Valid @RequestBody CategoriaRequest request) {
        return catalogoService.crearCategoria(negocioId, usuario.id(), request);
    }

    @Operation(
            summary = "Actualizar categoría",
            tags = "Categorías",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "Bebidas frías"
                                    }
                                    """))))
    @PutMapping("/categorias/{categoriaId}")
    public CategoriaResponse actualizarCategoria(
            @PathVariable Long negocioId,
            @PathVariable Long categoriaId,
            @AuthenticationPrincipal AuthenticatedUser usuario,
            @Valid @RequestBody CategoriaRequest request) {
        return catalogoService.actualizarCategoria(
                negocioId, usuario.id(), categoriaId, request);
    }

    @Operation(summary = "Desactivar categoría", tags = "Categorías")
    @PatchMapping("/categorias/{categoriaId}/desactivar")
    public CategoriaResponse desactivarCategoria(
            @PathVariable Long negocioId, @PathVariable Long categoriaId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.desactivarCategoria(negocioId, usuario.id(), categoriaId);
    }

    @Operation(summary = "Reactivar categoría", tags = "Categorías")
    @PatchMapping("/categorias/{categoriaId}/reactivar")
    public CategoriaResponse reactivarCategoria(
            @PathVariable Long negocioId, @PathVariable Long categoriaId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.reactivarCategoria(negocioId, usuario.id(), categoriaId);
    }

    @Operation(summary = "Listar unidades de medida", tags = "Unidades de medida")
    @GetMapping("/unidades-medida")
    public List<UnidadMedidaResponse> listarUnidades(
            @PathVariable Long negocioId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.listarUnidades(negocioId, usuario.id());
    }

    @Operation(
            summary = "Crear unidad de medida",
            tags = "Unidades de medida",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "Kilogramo"
                                    }
                                    """))))
    @PostMapping("/unidades-medida")
    @ResponseStatus(HttpStatus.CREATED)
    public UnidadMedidaResponse crearUnidad(
            @PathVariable Long negocioId,
            @AuthenticationPrincipal AuthenticatedUser usuario,
            @Valid @RequestBody UnidadMedidaRequest request) {
        return catalogoService.crearUnidad(negocioId, usuario.id(), request);
    }

    @Operation(
            summary = "Renombrar unidad de medida",
            tags = "Unidades de medida",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "nombre": "Kilogramo"
                                    }
                                    """))))
    @PutMapping("/unidades-medida/{unidadId}")
    public UnidadMedidaResponse renombrarUnidad(
            @PathVariable Long negocioId, @PathVariable Long unidadId,
            @AuthenticationPrincipal AuthenticatedUser usuario,
            @Valid @RequestBody UnidadMedidaRequest request) {
        return catalogoService.renombrarUnidad(
                negocioId, usuario.id(), unidadId, request);
    }

    @Operation(summary = "Desactivar unidad de medida", tags = "Unidades de medida")
    @PatchMapping("/unidades-medida/{unidadId}/desactivar")
    public UnidadMedidaResponse desactivarUnidad(
            @PathVariable Long negocioId, @PathVariable Long unidadId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.desactivarUnidad(negocioId, usuario.id(), unidadId);
    }

    @Operation(summary = "Reactivar unidad de medida", tags = "Unidades de medida")
    @PatchMapping("/unidades-medida/{unidadId}/reactivar")
    public UnidadMedidaResponse reactivarUnidad(
            @PathVariable Long negocioId, @PathVariable Long unidadId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.reactivarUnidad(negocioId, usuario.id(), unidadId);
    }

    @Operation(summary = "Listar productos", tags = "Productos")
    @GetMapping("/productos")
    public List<ProductoResponse> listarProductos(
            @PathVariable Long negocioId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.listarProductos(negocioId, usuario.id());
    }

    @Operation(summary = "Consultar producto", tags = "Productos")
    @GetMapping("/productos/{productoId}")
    public ProductoResponse consultarProducto(
            @PathVariable Long negocioId, @PathVariable Long productoId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.consultarProducto(negocioId, usuario.id(), productoId);
    }

    @Operation(
            summary = "Crear producto",
            tags = "Productos",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "categoriaId": 1,
                                      "unidadMedidaId": 1,
                                      "codigoBarras": "7501234567890",
                                      "nombre": "Agua mineral",
                                      "descripcion": "Botella de 1 litro",
                                      "precioCosto": 10.50,
                                      "precioVenta": 15.00,
                                      "stockMinimo": 5.000
                                    }
                                    """))))
    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crearProducto(
            @PathVariable Long negocioId,
            @AuthenticationPrincipal AuthenticatedUser usuario,
            @Valid @RequestBody CrearProductoRequest request) {
        return catalogoService.crearProducto(negocioId, usuario.id(), request);
    }

    @Operation(
            summary = "Actualizar producto",
            tags = "Productos",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "categoriaId": 1,
                                      "codigoBarras": "7501234567890",
                                      "nombre": "Agua mineral",
                                      "descripcion": "Botella de 1 litro",
                                      "precioCosto": 10.50,
                                      "precioVenta": 15.00,
                                      "stockMinimo": 5.000
                                    }
                                    """))))
    @PutMapping("/productos/{productoId}")
    public ProductoResponse actualizarProducto(
            @PathVariable Long negocioId, @PathVariable Long productoId,
            @AuthenticationPrincipal AuthenticatedUser usuario,
            @Valid @RequestBody ActualizarProductoRequest request) {
        return catalogoService.actualizarProducto(
                negocioId, usuario.id(), productoId, request);
    }

    @Operation(summary = "Desactivar producto", tags = "Productos")
    @PatchMapping("/productos/{productoId}/desactivar")
    public ProductoResponse desactivarProducto(
            @PathVariable Long negocioId, @PathVariable Long productoId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.desactivarProducto(negocioId, usuario.id(), productoId);
    }

    @Operation(summary = "Reactivar producto", tags = "Productos")
    @PatchMapping("/productos/{productoId}/reactivar")
    public ProductoResponse reactivarProducto(
            @PathVariable Long negocioId, @PathVariable Long productoId,
            @AuthenticationPrincipal AuthenticatedUser usuario) {
        return catalogoService.reactivarProducto(negocioId, usuario.id(), productoId);
    }
}
