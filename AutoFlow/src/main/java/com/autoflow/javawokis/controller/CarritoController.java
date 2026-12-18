package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.CarritoCantidadRequest;
import com.autoflow.javawokis.dto.CarritoItemRequest;
import com.autoflow.javawokis.dto.CarritoResponse;
import com.autoflow.javawokis.security.UsuarioPrincipal;
import com.autoflow.javawokis.service.CarritoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Carrito guardado en MySQL. Funciona con sesión (carrito de la cuenta) y sin sesión
 * (carrito de visitante ligado al id de la sesión HTTP); al iniciar sesión se juntan.
 */
@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping
    public CarritoResponse consultar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                     HttpServletRequest request) {
        return carritoService.consultar(idUsuario(usuario), idSesion(request));
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.OK)
    public CarritoResponse agregar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                   HttpServletRequest request,
                                   @Valid @RequestBody CarritoItemRequest body) {
        return carritoService.agregar(idUsuario(usuario), idSesion(request), body.productoId(), body.cantidad());
    }

    @PutMapping("/items/{productoId}")
    public CarritoResponse actualizar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                      HttpServletRequest request,
                                      @PathVariable Long productoId,
                                      @Valid @RequestBody CarritoCantidadRequest body) {
        return carritoService.actualizar(idUsuario(usuario), idSesion(request), productoId, body.cantidad());
    }

    @DeleteMapping("/items/{productoId}")
    public CarritoResponse quitar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                  HttpServletRequest request,
                                  @PathVariable Long productoId) {
        return carritoService.quitar(idUsuario(usuario), idSesion(request), productoId);
    }

    @DeleteMapping
    public CarritoResponse vaciar(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                  HttpServletRequest request) {
        return carritoService.vaciar(idUsuario(usuario), idSesion(request));
    }

    private Long idUsuario(UsuarioPrincipal usuario) {
        return usuario == null ? null : usuario.getId();
    }

    /** Id de la sesión HTTP; la crea si no existe para poder guardar el carrito del visitante. */
    private String idSesion(HttpServletRequest request) {
        return request.getSession(true).getId();
    }
}
