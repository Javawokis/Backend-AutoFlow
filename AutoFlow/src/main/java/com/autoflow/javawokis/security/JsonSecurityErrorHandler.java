package com.autoflow.javawokis.security;

import com.autoflow.javawokis.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Respuestas de Spring Security.
 * Rutas /api/**: 401 (sin sesión) y 403 (sin rol) en JSON, sin redirigir.
 * Páginas HTML protegidas: redirige al login o al inicio, para que el navegador muestre algo útil.
 */
@Component
@RequiredArgsConstructor
public class JsonSecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final String LOGIN_PAGE = "/html/login.html";
    private static final String HOME_PAGE = "/index.html";

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        if (esApi(request)) {
            escribir(response, request, HttpStatus.UNAUTHORIZED, "Debes iniciar sesión");
        } else {
            // Al terminar el login, regresa a la página protegida que se pidió.
            String volver = request.getRequestURI().endsWith("/mis-pedidos.html") ? "?volver=pedidos"
                    : request.getRequestURI().endsWith("/administracion-productos.html") ? "?volver=admin" : "";
            response.sendRedirect(request.getContextPath() + LOGIN_PAGE + volver);
        }
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        if (esApi(request)) {
            escribir(response, request, HttpStatus.FORBIDDEN, "No tienes permiso para esta acción");
        } else {
            response.sendRedirect(request.getContextPath() + HOME_PAGE);
        }
    }

    private boolean esApi(HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + "/api/");
    }

    /** Escribe el error con el formato único de la API (ErrorResponse). También lo usa UsuarioActivoFilter. */
    void escribir(HttpServletResponse response, HttpServletRequest request,
                  HttpStatus status, String mensaje) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ErrorResponse body = ErrorResponse.of(status.value(), status.getReasonPhrase(), mensaje,
                request.getRequestURI());
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
