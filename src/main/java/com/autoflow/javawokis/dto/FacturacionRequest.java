package com.autoflow.javawokis.dto;

import jakarta.validation.constraints.*;

public record FacturacionRequest(
        @NotBlank(message = "El nombre de facturación es obligatorio")
        @Size(max = 120, message = "El nombre admite hasta 120 caracteres")
        String nombre,

        @NotBlank(message = "El correo de facturación es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 150, message = "El correo es demasiado largo")
        String email,

        @NotBlank(message = "El uso de CFDI es obligatorio")
        @Pattern(regexp = "^[A-Z][0-9]{2}$", message = "El uso de CFDI no es válido (ej. G03)")
        String usoCfdi,

        @Size(max = 150, message = "La calle admite hasta 150 caracteres")
        String calle,

        @NotBlank(message = "La ciudad es obligatoria")
        @Size(max = 80, message = "La ciudad admite hasta 80 caracteres")
        String ciudad,

        @NotBlank(message = "El código postal es obligatorio")
        @Pattern(regexp = "^[0-9]{5}$", message = "El código postal debe tener 5 dígitos")
        String codigoPostal
) {
}
