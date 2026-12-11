package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.DatosFacturacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DatosFacturacionRepository extends JpaRepository<DatosFacturacion, Long> {
    List<DatosFacturacion> findByUsuarioId(Long usuarioId);
}
