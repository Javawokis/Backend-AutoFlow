package com.autoflow.javawokis.dto;

import com.autoflow.javawokis.model.Rol;
import com.autoflow.javawokis.model.Usuario;

/** Datos públicos del usuario; nunca incluye el hash de la contraseña. */
public record UsuarioResponse(Long id, String nombreCompleto, String email, String telefono, Rol rol) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombreCompleto(), u.getEmail(), u.getTelefono(), u.getRol());
    }
}
