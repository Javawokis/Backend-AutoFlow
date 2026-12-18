package com.autoflow.javawokis.dto;

import java.math.BigDecimal;
import java.util.List;

public record CarritoResponse(
        List<Item> items,
        int totalItems,
        BigDecimal subtotal
) {
    public record Item(Long productoId, String nombre, String descripcion,
                       BigDecimal precio, String icono, Integer cantidad) {
    }
}
