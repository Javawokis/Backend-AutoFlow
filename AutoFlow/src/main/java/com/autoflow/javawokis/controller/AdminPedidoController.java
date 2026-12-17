package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.dto.PedidoResponse;
import com.autoflow.javawokis.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Opcional en el diseño: todas las ventas (aún sin pantalla en el front). */
@RestController
@RequestMapping("/api/admin/pedidos")
@RequiredArgsConstructor
public class AdminPedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public PageResponse<PedidoResponse> listar(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return pedidoService.listarTodos(page, size);
    }
}
