package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.MetodoPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Checkout: el servidor recupera los productos y cantidades del carrito persistido en MySQL. */
public record PedidoRequest(
        @NotNull(message = "Los datos de facturación son obligatorios")
        @Valid
        FacturacionRequest facturacion,

        @NotNull(message = "El método de pago es obligatorio")
        MetodoPago metodoPago,

        @Size(max = 20, message = "El cupón admite hasta 20 caracteres")
        String codigoCupon
) {
}
