package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.TipoProducto;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/** Cuerpo de POST y PUT /api/admin/productos. */
public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 70, message = "El nombre admite hasta 70 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 180, message = "La descripción admite hasta 180 caracteres")
        String descripcion,

        @NotNull(message = "El tipo es obligatorio (PLAN o MODULO)")
        TipoProducto tipo,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "El precio admite 8 enteros y 2 decimales")
        BigDecimal precio,

        @Size(max = 50, message = "El icono admite hasta 50 caracteres")
        String icono,

        @Size(max = 40, message = "La etiqueta admite hasta 40 caracteres")
        String etiqueta,

        Boolean destacado,

        Boolean activo,

        @Size(max = 10, message = "Se admiten hasta 10 características")
        List<@Size(max = 150, message = "Cada característica admite hasta 150 caracteres") String> caracteristicas
) {
}
