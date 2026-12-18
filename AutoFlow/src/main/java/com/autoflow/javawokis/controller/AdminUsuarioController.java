package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.AdminUsuarioResponse;
import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.security.UsuarioPrincipal;
import com.autoflow.javawokis.service.AdminUsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Usuarios para la pestaña Usuarios del panel: listar y activar o desactivar cuentas (no cambia roles). */
@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
public class AdminUsuarioController {

    private final AdminUsuarioService adminUsuarioService;

    @GetMapping
    public PageResponse<AdminUsuarioResponse> listar(@RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "50") int size) {
        return adminUsuarioService.listar(page, size);
    }

    @PatchMapping("/{id}/activo")
    public AdminUsuarioResponse cambiarEstado(@PathVariable Long id,
                                              @RequestParam boolean valor,
                                              @AuthenticationPrincipal UsuarioPrincipal administrador) {
        return adminUsuarioService.cambiarEstado(id, valor, administrador.getId());
    }
}
