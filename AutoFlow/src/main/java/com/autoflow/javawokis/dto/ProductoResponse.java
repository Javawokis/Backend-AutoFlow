package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.Producto;
import com.autoflow.javawokis.model.ProductoCaracteristica;
import com.autoflow.javawokis.model.TipoProducto;

import java.math.BigDecimal;
import java.util.List;

/** Producto del catálogo. El precio es sin IVA. */
public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        TipoProducto tipo,
        BigDecimal precio,
        String icono,
        String etiqueta,
        boolean destacado,
        boolean activo,
        List<String> caracteristicas
) {
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(), p.getTipo(), p.getPrecio(),
                p.getIcono(), p.getEtiqueta(), p.isDestacado(), p.isActivo(),
                p.getCaracteristicas().stream().map(ProductoCaracteristica::getTexto).toList());
    }
}
