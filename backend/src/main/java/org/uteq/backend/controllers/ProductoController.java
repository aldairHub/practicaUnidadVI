package org.uteq.backend.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.uteq.backend.dto.ApiResponse;
import org.uteq.backend.dto.ProductoRequest;
import org.uteq.backend.dto.ProductoResponse;
import org.uteq.backend.service.ProductoService;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    // GET /api/productos?buscar=&categoria=
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductoResponse>>> listar(
            @RequestParam(required = false) String buscar,
            @RequestParam(required = false) String categoria) {
        return ResponseEntity.ok(
                ApiResponse.ok("OK", productoService.listar(buscar, categoria)));
    }

    // GET /api/productos/categorias  (debe ir ANTES de /{id})
    @GetMapping("/categorias")
    public ResponseEntity<ApiResponse<List<String>>> categorias() {
        return ResponseEntity.ok(
                ApiResponse.ok("OK", productoService.listarCategorias()));
    }

    // GET /api/productos/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoResponse>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.ok("OK", productoService.obtenerPorId(id)));
    }

    // POST /api/productos
    @PostMapping
    public ResponseEntity<ApiResponse<ProductoResponse>> crear(
            @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Producto creado", productoService.crear(request)));
    }

    // PUT /api/productos/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoResponse>> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(
                ApiResponse.ok("Producto actualizado", productoService.actualizar(id, request)));
    }

    // DELETE /api/productos/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok("Producto eliminado"));
    }
}
