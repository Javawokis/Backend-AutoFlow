package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.*;
import com.autoflow.javawokis.exception.ConflictoException;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.exception.SolicitudInvalidaException;
import com.autoflow.javawokis.model.*;
import com.autoflow.javawokis.repository.PedidoRepository;
import com.autoflow.javawokis.repository.ProductoRepository;
import com.autoflow.javawokis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Checkout con pago simulado (D6) y cálculo de totales en el backend (D2). El carrito vive en localStorage. */
@Service
@RequiredArgsConstructor
public class PedidoService {

    public static final BigDecimal TASA_IVA = new BigDecimal("0.16");
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CuponService cuponService;

    /**
     * Recibe los productos del carrito (localStorage), toma los precios de la tabla producto,
     * calcula totales y guarda el pedido con su detalle en una sola transacción.
     */
    @Transactional
    public PedidoResponse crear(Long usuarioId, PedidoRequest req) {
        // Junta renglones repetidos del mismo producto.
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (PedidoItemRequest item : req.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }
        if (cantidades.values().stream().anyMatch(c -> c > 99)) {
            throw new SolicitudInvalidaException("La cantidad máxima por producto es 99");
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
                .estado(EstadoPedido.PAGADO)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            Producto producto = productoRepository.findById(e.getKey())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Un producto de tu carrito ya no existe; quítalo e intenta de nuevo"));
            if (!producto.isActivo()) {
                throw new ConflictoException("El producto \"" + producto.getNombre()
                        + "\" ya no está disponible; quítalo del carrito");
            }
            int cantidad = e.getValue();
            pedido.agregarDetalle(DetallePedido.builder()
                    .producto(producto)
                    .cantidad(cantidad)
                    .precioUnitario(producto.getPrecio())
                    .build());
            subtotal = subtotal.add(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        }

        Totales t = calcularTotales(subtotal, cupon == null ? null : cupon.getPorcentaje());
        pedido.setSubtotal(t.subtotal());
        pedido.setDescuento(t.descuento());
        pedido.setIva(t.iva());
        pedido.setTotal(t.total());

        return toResponse(pedidoRepository.save(pedido), true);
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
        return PageResponse.from(pedidoRepository.findAllByOrderByFechaDesc(pageable), p -> toResponse(p, false));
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
        String clienteEmail = conDetalles ? null : p.getUsuario().getEmail();
        return new PedidoResponse(p.getId(), p.getFecha(), p.getEstado(), clienteEmail, p.getMetodoPago(),
                p.getCodigoCupon(),
                new PedidoResponse.FacturacionResponse(p.getFacturacionNombre(), p.getFacturacionEmail(),
                        p.getUsoCfdi(), p.getCalle(), p.getCiudad(), p.getCodigoPostal()),
                detalles, p.getSubtotal(), p.getDescuento(), p.getIva(), p.getTotal());
    }
}
