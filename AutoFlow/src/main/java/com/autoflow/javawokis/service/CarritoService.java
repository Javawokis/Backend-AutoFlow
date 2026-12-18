package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.CarritoResponse;
import com.autoflow.javawokis.exception.ConflictoException;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.exception.SolicitudInvalidaException;
import com.autoflow.javawokis.model.Carrito;
import com.autoflow.javawokis.model.DetalleCarrito;
import com.autoflow.javawokis.model.Producto;
import com.autoflow.javawokis.repository.CarritoRepository;
import com.autoflow.javawokis.repository.ProductoRepository;
import com.autoflow.javawokis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Reglas del carrito: un producto una sola vez por carrito, de 1 a 99 unidades, solo productos activos. */
@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public CarritoResponse consultar(Long usuarioId, String sessionId) {
        Carrito carrito = buscarCarrito(usuarioId, sessionId).orElse(null);
        return convertir(carrito);
    }

    @Transactional
    public CarritoResponse agregar(Long usuarioId, String sessionId, Long productoId, int cantidad) {
        Carrito carrito = obtenerOCrear(usuarioId, sessionId);
        Producto producto = productoRepository.findByIdAndActivoTrue(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto no existe o ya no está disponible"));

        DetalleCarrito detalle = carrito.getDetalles().stream()
                .filter(d -> d.getProducto().getId().equals(productoId))
                .findFirst().orElse(null);

        int nuevaCantidad = cantidad + (detalle == null ? 0 : detalle.getCantidad());
        if (nuevaCantidad > 99) {
            throw new ConflictoException("No puedes agregar más de 99 unidades del mismo producto");
        }
        if (detalle == null) {
            carrito.agregarDetalle(DetalleCarrito.builder()
                    .producto(producto)
                    .cantidad(cantidad)
                    .build());
        } else {
            detalle.setCantidad(nuevaCantidad);
            carrito.actualizarFecha();
        }
        return convertir(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse actualizar(Long usuarioId, String sessionId, Long productoId, int cantidad) {
        Carrito carrito = obtenerOCrear(usuarioId, sessionId);
        DetalleCarrito detalle = buscarDetalle(carrito, productoId);
        detalle.setCantidad(cantidad);
        carrito.actualizarFecha();
        return convertir(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse quitar(Long usuarioId, String sessionId, Long productoId) {
        Carrito carrito = obtenerOCrear(usuarioId, sessionId);
        DetalleCarrito detalle = buscarDetalle(carrito, productoId);
        carrito.quitarDetalle(detalle);
        return convertir(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse vaciar(Long usuarioId, String sessionId) {
        Carrito carrito = obtenerOCrear(usuarioId, sessionId);
        carrito.getDetalles().clear();
        carrito.actualizarFecha();
        return convertir(carritoRepository.save(carrito));
    }

    /** Se usa al iniciar sesión para trasladar el carrito anónimo a la cuenta del cliente. */
    @Transactional
    public void vincularSesion(Long usuarioId, String sessionIdAnterior) {
        if (sessionIdAnterior == null || sessionIdAnterior.isBlank()) return;

        Carrito invitado = carritoRepository.findBySessionId(sessionIdAnterior).orElse(null);
        if (invitado == null) return;

        Carrito cuenta = carritoRepository.findByUsuarioId(usuarioId).orElseGet(() -> {
            Carrito nuevo = new Carrito();
            nuevo.setUsuario(usuarioRepository.getReferenceById(usuarioId));
            return nuevo;
        });

        for (DetalleCarrito itemInvitado : invitado.getDetalles()) {
            Long productoId = itemInvitado.getProducto().getId();
            DetalleCarrito existente = cuenta.getDetalles().stream()
                    .filter(d -> d.getProducto().getId().equals(productoId))
                    .findFirst().orElse(null);
            int cantidad = itemInvitado.getCantidad() + (existente == null ? 0 : existente.getCantidad());
            if (existente != null) {
                existente.setCantidad(Math.min(cantidad, 99));
            } else {
                cuenta.agregarDetalle(DetalleCarrito.builder()
                        .producto(itemInvitado.getProducto())
                        .cantidad(Math.min(itemInvitado.getCantidad(), 99))
                        .build());
            }
        }
        cuenta.actualizarFecha();
        carritoRepository.save(cuenta);
        carritoRepository.delete(invitado);
    }

    /** Entidad del carrito autenticado, utilizada por el checkout dentro de su transacción. */
    @Transactional(readOnly = true)
    public Carrito obtenerParaUsuario(Long usuarioId) {
        return carritoRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new SolicitudInvalidaException("Tu carrito está vacío"));
    }

    private Optional<Carrito> buscarCarrito(Long usuarioId, String sessionId) {
        if (usuarioId != null) return carritoRepository.findByUsuarioId(usuarioId);
        if (sessionId == null || sessionId.isBlank()) return Optional.empty();
        return carritoRepository.findBySessionId(sessionId);
    }

    private Carrito obtenerOCrear(Long usuarioId, String sessionId) {
        Optional<Carrito> existente = buscarCarrito(usuarioId, sessionId);
        if (existente.isPresent()) return existente.get();

        if (usuarioId == null && (sessionId == null || sessionId.isBlank())) {
            throw new IllegalArgumentException("Se requiere una sesión para administrar el carrito");
        }
        Carrito nuevo = new Carrito();
        if (usuarioId != null) nuevo.setUsuario(usuarioRepository.getReferenceById(usuarioId));
        else nuevo.setSessionId(sessionId);
        nuevo.actualizarFecha();
        return carritoRepository.save(nuevo);
    }

    private DetalleCarrito buscarDetalle(Carrito carrito, Long productoId) {
        return carrito.getDetalles().stream()
                .filter(d -> d.getProducto().getId().equals(productoId))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto no está en tu carrito"));
    }

    /**
     * Borra los carritos de visitante que nadie ha tocado desde la fecha indicada
     * (los visitantes que nunca iniciaron sesión). Los carritos de cuentas no se tocan.
     */
    @Transactional
    public int borrarCarritosDeVisitanteAnterioresA(LocalDateTime limite) {
        List<Carrito> abandonados = carritoRepository.findByUsuarioIsNullAndFechaActualizacionBefore(limite);
        carritoRepository.deleteAll(abandonados);
        return abandonados.size();
    }

    /** Convierte la entidad al JSON del front; un carrito inexistente se muestra vacío. */
    private CarritoResponse convertir(Carrito carrito) {
        if (carrito == null) return new CarritoResponse(java.util.List.of(), 0, BigDecimal.ZERO.setScale(2));
        var items = carrito.getDetalles().stream().map(d -> new CarritoResponse.Item(
                d.getProducto().getId(), d.getProducto().getNombre(), d.getProducto().getDescripcion(),
                d.getProducto().getPrecio(), d.getProducto().getIcono(), d.getCantidad())).toList();
        int total = carrito.getDetalles().stream().mapToInt(DetalleCarrito::getCantidad).sum();
        BigDecimal subtotal = carrito.getDetalles().stream()
                .map(d -> d.getProducto().getPrecio().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CarritoResponse(items, total, subtotal.setScale(2, java.math.RoundingMode.HALF_UP));
    }
}
