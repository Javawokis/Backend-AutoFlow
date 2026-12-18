package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.dto.ProductoRequest;
import com.autoflow.javawokis.dto.ProductoResponse;
import com.autoflow.javawokis.model.TipoProducto;
import com.autoflow.javawokis.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** CRUD de productos para administradores (SecurityConfig exige ROLE_ADMIN). */
@RestController
@RequestMapping("/api/admin/productos")
@RequiredArgsConstructor
public class AdminProductoController {

    private final ProductoService productoService;

    @GetMapping
    public PageResponse<ProductoResponse> listar(@RequestParam(required = false) String buscar,
                                                 @RequestParam(required = false) TipoProducto tipo,
                                                 @RequestParam(required = false) Boolean activo,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return productoService.buscarAdmin(buscar, tipo, activo, page, size);
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtenerAdmin(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest req) {
        return productoService.crear(req);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return productoService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}
