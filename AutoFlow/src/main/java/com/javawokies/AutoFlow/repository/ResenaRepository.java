package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByVisibleTrueOrderByFechaDesc(); // Mostrar en el sitio
    List<Resena> findByUsuarioId(Long usuarioId);
}
