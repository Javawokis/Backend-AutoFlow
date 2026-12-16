package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.ContactoRequest;
import com.autoflow.javawokis.dto.MensajeContactoResponse;
import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.model.MensajeContacto;
import com.autoflow.javawokis.repository.MensajeContactoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactoService {

    private final MensajeContactoRepository mensajeRepository;

    @Transactional
    public void guardar(ContactoRequest req) {
        mensajeRepository.save(MensajeContacto.builder()
                .nombre(req.nombre().trim())
                .email(req.email().trim())
                .nombreComercio(req.nombreComercio() == null || req.nombreComercio().isBlank()
                        ? null : req.nombreComercio().trim())
                .motivo(req.motivo())
                .mensaje(req.mensaje().trim())
                .build());
    }

    @Transactional(readOnly = true)
    public PageResponse<MensajeContactoResponse> listar(Boolean atendido, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        Page<MensajeContacto> resultado = (atendido == null)
                ? mensajeRepository.findAllByOrderByFechaDesc(pageable)
                : mensajeRepository.findByAtendidoOrderByFechaDesc(atendido, pageable);
        return PageResponse.from(resultado, MensajeContactoResponse::from);
    }

    @Transactional
    public MensajeContactoResponse marcarAtendido(Long id, boolean atendido) {
        MensajeContacto m = mensajeRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no encontrado"));
        m.setAtendido(atendido);
        return MensajeContactoResponse.from(m);
    }
}
