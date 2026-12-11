package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.Pedido;
import com.javawokies.AutoFlow.enums.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioId(Long usuarioId);
    List<Pedido> findByUsuarioIdAndEstado(Long usuarioId, EstadoPedido estado); // pedido_usuario_estado
    List<Pedido> findByComercioId(Long comercioId);
}
