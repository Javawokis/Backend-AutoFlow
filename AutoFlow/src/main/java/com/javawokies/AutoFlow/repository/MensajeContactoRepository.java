package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.MensajeContacto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {
    List<MensajeContacto> findByAtendidoFalseOrderByFechaDesc();    // Bandeja pendiente
}
