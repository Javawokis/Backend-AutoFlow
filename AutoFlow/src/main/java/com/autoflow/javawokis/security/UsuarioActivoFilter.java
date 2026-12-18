package com.autoflow.javawokis.security;

import com.autoflow.javawokis.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Invalida sesiones existentes cuando una cuenta fue desactivada desde administración.
 * Revisa en cada petición con sesión si la cuenta sigue activa (una consulta a MySQL).
 */
@RequiredArgsConstructor
public class UsuarioActivoFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;
    private final JsonSecurityErrorHandler errorHandler;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UsuarioPrincipal principal
                && !usuarioRepository.existsByIdAndActivoTrue(principal.getId())) {

            SecurityContextHolder.clearContext();
            HttpSession session = request.getSession(false);
            if (session != null) {
                try {
                    session.invalidate();
                } catch (IllegalStateException ignored) {
                    // Otra solicitud pudo invalidar la sesión en paralelo.
                }
            }

            if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                // Mismo formato de error que el resto de la API.
                errorHandler.escribir(response, request, HttpStatus.UNAUTHORIZED,
                        "La cuenta está desactivada. Inicia sesión con otra cuenta.");
            } else {
                response.sendRedirect(request.getContextPath() + "/html/login.html?motivo=cuenta-desactivada");
            }
            return;
        }

        filterChain.doFilter(request, response);
    }
}
