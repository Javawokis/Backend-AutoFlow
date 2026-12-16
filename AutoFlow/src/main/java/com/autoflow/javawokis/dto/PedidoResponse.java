package com.autoflow.javawokis.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.autoflow.javawokis.model.EstadoPedido;
import com.autoflow.javawokis.model.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PedidoResponse(
        Long id,
        LocalDateTime fecha,
        EstadoPedido estado,
        String clienteEmail,
        MetodoPago metodoPago,
        String codigoCupon,
        FacturacionResponse facturacion,
        List<DetallePedidoResponse> detalles,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal iva,
        BigDecimal total
) {
    public record FacturacionResponse(String nombre, String email, String usoCfdi,
                                      String calle, String ciudad, String codigoPostal) {
    }
}
