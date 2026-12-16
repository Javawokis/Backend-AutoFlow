package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.CuponResponse;
import com.autoflow.javawokis.service.CuponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Valida un cupón para mostrar el descuento en el checkout. */
@RestController
@RequestMapping("/api/cupones")
@RequiredArgsConstructor
public class CuponController {

    private final CuponService cuponService;

    @GetMapping("/{codigo}")
    public CuponResponse validar(@PathVariable String codigo) {
        return cuponService.validar(codigo);
    }
}
