package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.dto.ProductoRequest;
import com.autoflow.javawokis.dto.ProductoResponse;
import com.autoflow.javawokis.exception.ConflictoException;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.model.Producto;
import com.autoflow.javawokis.model.TipoProducto;
import com.autoflow.javawokis.repository.DetallePedidoRepository;
import com.autoflow.javawokis.repository.ProductoRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Catálogo público y administración de productos. */
@Service
@RequiredArgsConstructor
public class ProductoService {

    private static final int TAMANO_MAXIMO = 50;

    private final ProductoRepository productoRepository;
    private final DetallePedidoRepository detallePedidoRepository;

    // ---------- Catálogo público ----------

    @Transactional(readOnly = true)
    public List<ProductoResponse> listarActivos(TipoProducto tipo) {
        List<Producto> productos = (tipo == null)
                ? productoRepository.findByActivoTrueOrderByTipoAscPrecioAsc()
                : productoRepository.findByActivoTrueAndTipoOrderByPrecioAsc(tipo);
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerActivo(Long id) {
        return productoRepository.findByIdAndActivoTrue(id)
                .map(ProductoResponse::from)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    // ---------- Administración ----------

    @Transactional(readOnly = true)
    public PageResponse<ProductoResponse> buscarAdmin(String buscar, TipoProducto tipo, Boolean activo,
                                                      int page, int size) {
        int pagina = Math.max(page, 0);
        int tamano = Math.min(Math.max(size, 1), TAMANO_MAXIMO);
        PageRequest pageable = PageRequest.of(pagina, tamano, Sort.by("id").ascending());
        Page<Producto> resultado = productoRepository.findAll(filtros(buscar, tipo, activo), pageable);
        return PageResponse.from(resultado, ProductoResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerAdmin(Long id) {
        return ProductoResponse.from(buscarPorId(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        if (productoRepository.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new ConflictoException("Ya existe un producto con ese nombre");
        }
        Producto producto = new Producto();
        aplicar(producto, req);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto producto = buscarPorId(id);
        if (productoRepository.existsByNombreIgnoreCaseAndIdNot(req.nombre().trim(), id)) {
            throw new ConflictoException("Ya existe un producto con ese nombre");
        }
        aplicar(producto, req);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    /** Borra el producto. Si ya se vendió responde 409 y hay que marcarlo inactivo (D8). */
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        if (detallePedidoRepository.existsByProductoId(id)) {
            throw new ConflictoException("El producto ya tiene ventas; márcalo como inactivo en lugar de borrarlo");
        }
        productoRepository.delete(producto);
    }

    private Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado"));
    }

    private void aplicar(Producto p, ProductoRequest req) {
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion().trim());
        p.setTipo(req.tipo());
        p.setPrecio(req.precio());
        p.setIcono(vacioANull(req.icono()));
        p.setEtiqueta(vacioANull(req.etiqueta()));
        p.setDestacado(Boolean.TRUE.equals(req.destacado()));
        p.setActivo(req.activo() == null || req.activo());
        if (req.caracteristicas() != null) {
            p.reemplazarCaracteristicas(req.caracteristicas());
        }
    }

    private static String vacioANull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static Specification<Producto> filtros(String buscar, TipoProducto tipo, Boolean activo) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (buscar != null && !buscar.isBlank()) {
                String patron = "%" + buscar.trim().toLowerCase(Locale.ROOT) + "%";
                condiciones.add(cb.or(
                        cb.like(cb.lower(root.get("nombre")), patron),
                        cb.like(cb.lower(root.get("descripcion")), patron)));
            }
            if (tipo != null) {
                condiciones.add(cb.equal(root.get("tipo"), tipo));
            }
            if (activo != null) {
                condiciones.add(cb.equal(root.get("activo"), activo));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
    }
}
