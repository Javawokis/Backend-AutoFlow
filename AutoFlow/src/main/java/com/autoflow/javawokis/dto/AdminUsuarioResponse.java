package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.Rol;
import com.autoflow.javawokis.model.Usuario;

import java.time.LocalDateTime;

/** Datos administrativos del usuario; nunca expone el hash de la contraseña. */
public record AdminUsuarioResponse(
        Long id,
        String nombreCompleto,
        String email,
        String telefono,
        Rol rol,
        boolean activo,
        LocalDateTime fechaRegistro
) {
    public static AdminUsuarioResponse from(Usuario usuario) {
        return new AdminUsuarioResponse(usuario.getId(), usuario.getNombreCompleto(), usuario.getEmail(),
                usuario.getTelefono(), usuario.getRol(), usuario.isActivo(), usuario.getFechaRegistro());
    }
}
