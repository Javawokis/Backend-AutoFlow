package com.autoflow.javawokis.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Revisa que el backend calcule los totales igual que el front (carrito.js). */
class PedidoServiceTest {

    @Test
    void calculaTotalesConCupon() {
        // 999 + 2 × 249 = 1497; AUTO10 = 10 %
        PedidoService.Totales t = PedidoService.calcularTotales(new BigDecimal("1497.00"), new BigDecimal("10.00"));

        assertThat(t.subtotal()).isEqualByComparingTo("1497.00");
        assertThat(t.descuento()).isEqualByComparingTo("149.70");
        assertThat(t.iva()).isEqualByComparingTo("215.57");
        assertThat(t.total()).isEqualByComparingTo("1562.87");
    }

    @Test
    void calculaTotalesSinCupon() {
        PedidoService.Totales t = PedidoService.calcularTotales(new BigDecimal("499.00"), null);

        assertThat(t.descuento()).isEqualByComparingTo("0.00");
        assertThat(t.iva()).isEqualByComparingTo("79.84");
        assertThat(t.total()).isEqualByComparingTo("578.84");
    }
}
