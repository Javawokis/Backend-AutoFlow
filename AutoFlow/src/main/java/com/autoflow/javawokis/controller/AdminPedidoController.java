package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.dto.PedidoResponse;
import com.autoflow.javawokis.dto.ResumenVentasResponse;
import com.autoflow.javawokis.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Pedidos de todos los clientes para la pestaña Pedidos del panel de administración. */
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

    /** Número de pedidos e importe total registrado, calculados en MySQL sobre todos los pedidos. */
    @GetMapping("/resumen")
    public ResumenVentasResponse resumen() {
        return pedidoService.resumen();
    }
}
