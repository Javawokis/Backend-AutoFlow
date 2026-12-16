package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.MensajeContactoResponse;
import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.service.ContactoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Opcional en el diseño: ver y marcar mensajes de contacto (aún sin pantalla en el front). */
@RestController
@RequestMapping("/api/admin/mensajes")
@RequiredArgsConstructor
public class AdminMensajeController {

    private final ContactoService contactoService;

    @GetMapping
    public PageResponse<MensajeContactoResponse> listar(@RequestParam(required = false) Boolean atendido,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        return contactoService.listar(atendido, page, size);
    }

    /** Marca el mensaje como atendido; ?valor=false lo regresa a pendiente. */
    @PatchMapping("/{id}/atendido")
    public MensajeContactoResponse marcarAtendido(@PathVariable Long id,
                                                  @RequestParam(defaultValue = "true") boolean valor) {
        return contactoService.marcarAtendido(id, valor);
    }
}
