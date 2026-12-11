package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.Comercio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComercioRepository extends JpaRepository<Comercio, Long> {
    List<Comercio> findByUsuarioId(Long usuarioId);
}
