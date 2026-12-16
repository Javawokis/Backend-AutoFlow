package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.CuponResponse;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.model.Cupon;
import com.autoflow.javawokis.repository.CuponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CuponService {

    private final CuponRepository cuponRepository;

    /** Devuelve el cupón activo; 404 si no existe o está inactivo (D4). */
    @Transactional(readOnly = true)
    public Cupon buscarActivo(String codigo) {
        return cuponRepository.findByCodigoIgnoreCaseAndActivoTrue(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("El cupón no existe o ya no está activo"));
    }

    @Transactional(readOnly = true)
    public CuponResponse validar(String codigo) {
        Cupon cupon = buscarActivo(codigo);
        return new CuponResponse(cupon.getCodigo(), cupon.getPorcentaje());
    }
}
