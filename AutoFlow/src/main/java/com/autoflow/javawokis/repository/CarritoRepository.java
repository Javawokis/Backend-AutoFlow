package com.autoflow.javawokis.repository;

import com.autoflow.javawokis.model.Carrito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Las búsquedas traen los renglones y productos en la misma consulta (EntityGraph). */
public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
    Optional<Carrito> findByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
    Optional<Carrito> findBySessionId(String sessionId);

    /** Carritos de visitante (sin usuario) sin cambios desde la fecha indicada. */
    List<Carrito> findByUsuarioIsNullAndFechaActualizacionBefore(LocalDateTime limite);
}
