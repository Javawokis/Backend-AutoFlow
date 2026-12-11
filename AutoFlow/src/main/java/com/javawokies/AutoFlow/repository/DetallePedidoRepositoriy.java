package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetallePedidoRepositoriy  extends JpaRepository<DetallePedido, Long> {
    List<DetallePedido> findByPedidoId(Long pedidoId);
    boolean existsByPedidoPedidoIdAndProductoId(Long pedidoId, Long productoId); // detalle_pedido_producto
}
