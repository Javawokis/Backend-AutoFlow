package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.ProductoResponse;
import com.autoflow.javawokis.model.TipoProducto;
import com.autoflow.javawokis.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Catálogo público: solo productos activos. */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) TipoProducto tipo) {
        return productoService.listarActivos(tipo);
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtenerActivo(id);
    }
}
