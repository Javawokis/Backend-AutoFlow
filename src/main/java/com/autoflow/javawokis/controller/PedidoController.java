package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.PedidoRequest;
import com.autoflow.javawokis.dto.PedidoResponse;
import com.autoflow.javawokis.security.UsuarioPrincipal;
import com.autoflow.javawokis.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    /** Checkout: recibe los productos del carrito (localStorage) y guarda el pedido. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(@AuthenticationPrincipal UsuarioPrincipal usuario,
                                @Valid @RequestBody PedidoRequest req) {
        return pedidoService.crear(usuario.getId(), req);
    }

    @GetMapping("/mios")
    public List<PedidoResponse> mios(@AuthenticationPrincipal UsuarioPrincipal usuario) {
        return pedidoService.listarDelUsuario(usuario.getId());
    }
}
