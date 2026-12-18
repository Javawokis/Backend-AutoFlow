package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.LoginRequest;
import com.autoflow.javawokis.dto.RegistroRequest;
import com.autoflow.javawokis.dto.UsuarioResponse;
import com.autoflow.javawokis.exception.ConflictoException;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.model.Rol;
import com.autoflow.javawokis.model.Usuario;
import com.autoflow.javawokis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    /** Crea un usuario CLIENTE. 409 si el correo ya existe. */
    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        String email = normalizarEmail(req.email());
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        Usuario usuario = Usuario.builder()
                .nombreCompleto(req.nombreCompleto().trim())
                .telefono(req.telefono())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .rol(Rol.CLIENTE)
                .activo(true)
                .build();
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    /**
     * Valida correo y contraseña con BCrypt. Lanza BadCredentialsException (401)
     * o DisabledException (403); el controlador guarda el resultado en la sesión.
     */
    public Authentication autenticar(LoginRequest req) {
        return authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(normalizarEmail(req.email()), req.password()));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerUsuario(Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
