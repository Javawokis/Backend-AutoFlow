package com.autoflow.javawokis.repository;

import com.autoflow.javawokis.model.EstadoPedido;
import com.autoflow.javawokis.model.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
    List<Pedido> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    /** Lista del panel de administración: incluye cliente y detalle de cada pedido. */
    @EntityGraph(attributePaths = {"usuario", "detalles", "detalles.producto"})
    Page<Pedido> findAllByOrderByFechaDesc(Pageable pageable);

    /** Cuántos pedidos hay sin contar los que tienen el estado indicado (CANCELADO). */
    long countByEstadoNot(EstadoPedido estado);

    /** Suma de todos los totales sin contar el estado indicado; 0 si no hay pedidos. */
    @Query("select coalesce(sum(p.total), 0) from Pedido p where p.estado <> :estado")
    BigDecimal sumarTotalExcepto(@Param("estado") EstadoPedido estado);
}
