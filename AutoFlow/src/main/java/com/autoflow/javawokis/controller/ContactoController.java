package com.autoflow.javawokis.controller;

import com.autoflow.javawokis.dto.ContactoRequest;
import com.autoflow.javawokis.dto.MensajeResponse;
import com.autoflow.javawokis.service.ContactoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacto")
@RequiredArgsConstructor
public class ContactoController {

    private final ContactoService contactoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MensajeResponse enviar(@Valid @RequestBody ContactoRequest req) {
        contactoService.guardar(req);
        return new MensajeResponse("Recibimos tu mensaje, te contactaremos pronto");
    }
}
