package com.autoflow.javawokis.repository;

import com.autoflow.javawokis.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    /** Sirve para saber si un producto ya se vendió (D8). */
    boolean existsByProductoId(Long productoId);
}
