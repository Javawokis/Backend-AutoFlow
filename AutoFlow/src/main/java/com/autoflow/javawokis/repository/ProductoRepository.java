package com.autoflow.javawokis.repository;

import com.autoflow.javawokis.model.Producto;
import com.autoflow.javawokis.model.TipoProducto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long>, JpaSpecificationExecutor<Producto> {

    @EntityGraph(attributePaths = "caracteristicas")
    List<Producto> findByActivoTrueOrderByTipoAscPrecioAsc();

    @EntityGraph(attributePaths = "caracteristicas")
    List<Producto> findByActivoTrueAndTipoOrderByPrecioAsc(TipoProducto tipo);

    @EntityGraph(attributePaths = "caracteristicas")
    Optional<Producto> findByIdAndActivoTrue(Long id);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
