package com.autoflow.javawokis.dto;

import java.math.BigDecimal;

public record DetallePedidoResponse(
        Long productoId,
        String nombre,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal importe
) {
}
