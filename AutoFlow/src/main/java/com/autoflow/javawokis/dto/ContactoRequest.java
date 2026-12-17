package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.MotivoContacto;
import jakarta.validation.constraints.*;

/** Cuerpo de POST /api/contacto. Las reglas copian las del front (contacto.js). */
public record ContactoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 150, message = "El correo es demasiado largo")
        String email,

        @Size(max = 120, message = "El nombre del comercio admite hasta 120 caracteres")
        String nombreComercio,

        @NotNull(message = "El motivo es obligatorio (PLANES, SOPORTE, VENTAS u OTRO)")
        MotivoContacto motivo,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(min = 10, max = 1000, message = "El mensaje debe tener entre 10 y 1000 caracteres")
        String mensaje
) {
}
