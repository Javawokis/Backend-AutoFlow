package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.*;
import com.autoflow.javawokis.exception.ConflictoException;
import com.autoflow.javawokis.exception.SolicitudInvalidaException;
import com.autoflow.javawokis.model.*;
import com.autoflow.javawokis.repository.CarritoRepository;
import com.autoflow.javawokis.repository.PedidoRepository;
import com.autoflow.javawokis.repository.ProductoRepository;
import com.autoflow.javawokis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Checkout con pago simulado (D6) y cálculo de totales en el backend (D2).
 * Los pedidos quedan con estado SIMULADO: son de demostración y no se cobra nada.
 */
@Service
@RequiredArgsConstructor
public class PedidoService {

    public static final BigDecimal TASA_IVA = new BigDecimal("0.16");
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CarritoRepository carritoRepository;
    private final CarritoService carritoService;
    private final CuponService cuponService;

    /**
     * Toma los productos del carrito guardado en MySQL, vuelve a leer los precios de la tabla producto,
     * calcula totales, guarda el pedido con su detalle y vacía el carrito, todo en una sola transacción.
     */
    @Transactional
    public PedidoResponse crear(Long usuarioId, PedidoRequest req) {
        Carrito carrito = carritoService.obtenerParaUsuario(usuarioId);
        if (carrito.getDetalles().isEmpty()) {
            // 400: la petición no se puede atender así, no es que falte un recurso.
            throw new SolicitudInvalidaException("Tu carrito está vacío");
        }

        Cupon cupon = null;
        if (req.codigoCupon() != null && !req.codigoCupon().isBlank()) {
            cupon = cuponService.buscarActivo(req.codigoCupon());
        }

        FacturacionRequest f = req.facturacion();
        Pedido pedido = Pedido.builder()
                .usuario(usuarioRepository.getReferenceById(usuarioId))
                .facturacionNombre(f.nombre().trim())
                .facturacionEmail(f.email().trim())
                .usoCfdi(f.usoCfdi())
                .calle(f.calle() == null || f.calle().isBlank() ? null : f.calle().trim())
                .ciudad(f.ciudad().trim())
                .codigoPostal(f.codigoPostal())
                .metodoPago(req.metodoPago())
                .codigoCupon(cupon == null ? null : cupon.getCodigo())
                .estado(EstadoPedido.SIMULADO)
                .build();

        // El precio siempre sale de la BD, nunca del navegador; un producto desactivado detiene la compra (409).
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetalleCarrito item : carrito.getDetalles()) {
            Producto producto = productoRepository.findByIdAndActivoTrue(item.getProducto().getId())
                    .orElseThrow(() -> new ConflictoException("Un producto del carrito ya no está disponible"));
            pedido.agregarDetalle(DetallePedido.builder()
                    .producto(producto)
                    .cantidad(item.getCantidad())
                    .precioUnitario(producto.getPrecio())
                    .build());
            subtotal = subtotal.add(producto.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad())));
        }

        Totales t = calcularTotales(subtotal, cupon == null ? null : cupon.getPorcentaje());
        pedido.setSubtotal(t.subtotal());
        pedido.setDescuento(t.descuento());
        pedido.setIva(t.iva());
        pedido.setTotal(t.total());

        Pedido guardado = pedidoRepository.save(pedido);
        // Con el pedido guardado, el carrito queda vacío.
        carrito.getDetalles().clear();
        carrito.actualizarFecha();
        carritoRepository.save(carrito);
        return toResponse(guardado, true);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarDelUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(p -> toResponse(p, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<PedidoResponse> listarTodos(int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        return PageResponse.from(pedidoRepository.findAllByOrderByFechaDesc(pageable), p -> toResponse(p, true));
    }

    /** Total registrado para el panel de administración: todos los pedidos excepto los cancelados. */
    @Transactional(readOnly = true)
    public ResumenVentasResponse resumen() {
        return new ResumenVentasResponse(pedidoRepository.countByEstadoNot(EstadoPedido.CANCELADO),
                pedidoRepository.sumarTotalExcepto(EstadoPedido.CANCELADO));
    }

    /** Subtotal − descuento = base; IVA 16% sobre la base; total = base + IVA. Igual que el front. */
    static Totales calcularTotales(BigDecimal subtotal, BigDecimal porcentajeDescuento) {
        BigDecimal sub = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuento = porcentajeDescuento == null
                ? BigDecimal.ZERO.setScale(2)
                : sub.multiply(porcentajeDescuento).divide(CIEN, 2, RoundingMode.HALF_UP);
        BigDecimal base = sub.subtract(descuento);
        BigDecimal iva = base.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        return new Totales(sub, descuento, iva, base.add(iva));
    }

    record Totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total) {
    }

    private PedidoResponse toResponse(Pedido p, boolean conDetalles) {
        List<DetallePedidoResponse> detalles = conDetalles
                ? p.getDetalles().stream().map(d -> new DetallePedidoResponse(
                        d.getProducto().getId(), d.getProducto().getNombre(), d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()))))
                .toList()
                : null;
        return new PedidoResponse(p.getId(), p.getFecha(), p.getEstado(), p.getUsuario().getEmail(), p.getMetodoPago(),
                p.getCodigoCupon(),
                new PedidoResponse.FacturacionResponse(p.getFacturacionNombre(), p.getFacturacionEmail(),
                        p.getUsoCfdi(), p.getCalle(), p.getCiudad(), p.getCodigoPostal()),
                detalles, p.getSubtotal(), p.getDescuento(), p.getIva(), p.getTotal());
    }
}
