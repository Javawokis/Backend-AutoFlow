package com.autoflow.javawokis.security;

import com.autoflow.javawokis.model.Usuario;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * Usuario guardado en la sesión. Es serializable porque vive en la HttpSession
 * y solo guarda lo necesario (no la entidad JPA completa).
 */
@Getter
public class UsuarioPrincipal implements UserDetails, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String email;
    private final String nombreCompleto;
    private final String rol;
    private final transient String passwordHash;
    private final boolean activo;

    public UsuarioPrincipal(Usuario u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.nombreCompleto = u.getNombreCompleto();
        this.rol = u.getRol().name();
        this.passwordHash = u.getPasswordHash();
        this.activo = u.isActivo();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
