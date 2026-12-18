package com.autoflow.javawokis.dto;

import java.math.BigDecimal;

/** Totales para el panel de administración: número de pedidos e importe total registrado (sin cancelados). */
public record ResumenVentasResponse(
        long totalPedidos,
        BigDecimal importeTotal
) {
}
