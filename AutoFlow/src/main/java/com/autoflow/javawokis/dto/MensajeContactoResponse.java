package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.MensajeContacto;
import com.autoflow.javawokis.model.MotivoContacto;

import java.time.LocalDateTime;

public record MensajeContactoResponse(
        Long id,
        String nombre,
        String email,
        String nombreComercio,
        MotivoContacto motivo,
        String mensaje,
        boolean atendido,
        LocalDateTime fecha
) {
    public static MensajeContactoResponse from(MensajeContacto m) {
        return new MensajeContactoResponse(m.getId(), m.getNombre(), m.getEmail(), m.getNombreComercio(),
                m.getMotivo(), m.getMensaje(), m.isAtendido(), m.getFecha());
    }
}
