package com.autoflow.javawokis.repository;

import com.autoflow.javawokis.model.MensajeContacto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {

    Page<MensajeContacto> findAllByOrderByFechaDesc(Pageable pageable);

    Page<MensajeContacto> findByAtendidoOrderByFechaDesc(boolean atendido, Pageable pageable);
}
