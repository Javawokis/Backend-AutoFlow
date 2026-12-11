package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.ProductoCaracteristica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoCaracteristicaRepository extends JpaRepository<ProductoCaracteristica, Long> {
    List<ProductoCaracteristica> findByProductoIdOrderByOrdenAsc(Long productoId);
}
