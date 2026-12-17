package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.MetodoPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Cuerpo de POST /api/pedidos. El carrito vive en localStorage, así que el navegador manda
 * los productos y cantidades; los precios los toma el backend de la tabla producto.
 */
public record PedidoRequest(
        @NotEmpty(message = "El carrito está vacío")
        @Size(max = 50, message = "Se admiten hasta 50 productos por pedido")
        List<@Valid @NotNull PedidoItemRequest> items,

        @NotNull(message = "Los datos de facturación son obligatorios")
        @Valid
        FacturacionRequest facturacion,

        @NotNull(message = "El método de pago es obligatorio")
        MetodoPago metodoPago,

        @Size(max = 20, message = "El cupón admite hasta 20 caracteres")
        String codigoCupon
) {
}
