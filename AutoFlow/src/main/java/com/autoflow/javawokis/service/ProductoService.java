package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.ProductoResponse;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.model.Producto;
import com.autoflow.javawokis.model.TipoProducto;
import com.autoflow.javawokis.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Catálogo público y administración de productos. */
@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    // ---------- Catálogo público ----------

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarActivos(TipoProducto tipo) {
        List<Producto> productos = (tipo == null)
                ? productoRepository.findByActivoTrueOrderByTipoAscPrecioAsc()
                : productoRepository.findByActivoTrueAndTipoOrderByPrecioAsc(tipo);
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerActivo(Long id) {
        return productoRepository.findByIdAndActivoTrue(id)
                .map(ProductoResponse::from)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }
}
