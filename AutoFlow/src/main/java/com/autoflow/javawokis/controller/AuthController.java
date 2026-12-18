package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.LoginRequest;
import com.autoflow.javawokis.dto.RegistroRequest;
import com.autoflow.javawokis.dto.UsuarioResponse;
import com.autoflow.javawokis.security.UsuarioPrincipal;
import com.autoflow.javawokis.service.AuthService;
import com.autoflow.javawokis.service.CarritoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

/**
 * Registro e inicio de sesión con cookie JSESSIONID (D3).
 * El cierre de sesión lo hace Spring Security en POST /api/auth/logout (ver SecurityConfig).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CarritoService carritoService;
    private final SecurityContextRepository securityContextRepository;
    private final SecurityContextHolderStrategy contextHolder = SecurityContextHolder.getContextHolderStrategy();

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest req) {
        return authService.registrar(req);
    }

    /**
     * Valida credenciales, crea la sesión y Tomcat manda la cookie JSESSIONID.
     * Si el visitante ya tenía un carrito, se pasa a su cuenta.
     */
    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest req,
                                 HttpServletRequest request, HttpServletResponse response) {
        // Id de la sesión de visitante: con él se encuentra su carrito antes de cambiarlo.
        String sessionIdAnterior = request.getSession(true).getId();
        Authentication auth = authService.autenticar(req);

        // Nuevo id de sesión al iniciar sesión (evita fijación de sesión).
        request.changeSessionId();
        SecurityContext context = contextHolder.createEmptyContext();
        context.setAuthentication(auth);
        contextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        UsuarioPrincipal principal = (UsuarioPrincipal) auth.getPrincipal();
        carritoService.vincularSesion(principal.getId(), sessionIdAnterior);
        return authService.obtenerUsuario(principal.getId());
    }

    /** Datos del usuario de la sesión; 401 si no hay sesión. */
    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return authService.obtenerUsuario(usuario.getId());
    }
}
