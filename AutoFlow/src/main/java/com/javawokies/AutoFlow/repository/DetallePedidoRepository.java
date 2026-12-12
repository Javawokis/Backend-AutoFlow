package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    List<DetallePedido> findByPedidoId(Long pedidoId);
    Optional<DetallePedido> findByPedidoIdAndProductoId(Long pedidoId, Long productoId);
    boolean existsByPedidoIdAndProductoId(Long pedidoId, Long productoId); //Detalle-pedido-producto
}
