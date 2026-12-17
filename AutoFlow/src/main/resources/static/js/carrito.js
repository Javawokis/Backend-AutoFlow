/** Checkout con carrito del servidor. Los precios y cantidades oficiales se leen desde MySQL. */
document.addEventListener("DOMContentLoaded", async () => {
    const METODOS = { card: "TARJETA", paypal: "PAYPAL", transfer: "TRANSFERENCIA" };
    let carritoActual = { items: [], totalItems: 0, subtotal: 0 };
    let cuponAplicado = null;
    let descuentoPorcentaje = 0;

    const money = AutoFlowApi.dinero;
    const esc = AutoFlowApi.escapar;
    const contenedor = document.getElementById("cart-items-container");
    const botonConfirmar = document.getElementById("confirm-pay-btn");

    function mostrarAlerta(mensaje, tipo = "danger") {
        const zona = document.getElementById("checkout-alert-container");
        if (!zona) return alert(mensaje);
        zona.innerHTML = `
            <div class="alert alert-${tipo} alert-dismissible fade show" role="alert">
                ${mensaje}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
            </div>`;
    }

    function actualizarTotales(subtotal) {
        const descuento = subtotal * (descuentoPorcentaje / 100);
        const base = subtotal - descuento;
        const iva = base * 0.16;
        const total = base + iva;
        document.getElementById("cart-subtotal").textContent = money(subtotal);
        document.getElementById("cart-iva").textContent = money(iva);
        document.getElementById("cart-total").textContent = `${money(total)} MXN`;
        const filaDescuento = document.getElementById("discount-row");
        if (descuento > 0) {
            filaDescuento.classList.remove("d-none");
            document.getElementById("cart-discount").textContent = `-${money(descuento)}`;
        } else {
            filaDescuento.classList.add("d-none");
        }
    }

    function actualizarBadge() {
        const badge = document.querySelector(".badge-carrito");
        if (badge) badge.textContent = carritoActual.totalItems || 0;
    }

    function renderizar() {
        if (!contenedor) return;
        const items = carritoActual.items || [];
        if (items.length === 0) {
            contenedor.innerHTML = `
                <div class="text-center py-4">
                    <i class="bi bi-cart-x fs-1 text-muted d-block mb-2"></i>
                    <p class="text-muted mb-3">Tu carrito está vacío.</p>
                    <a href="/html/productos.html" class="btn btn-sm btn-outline-primary">Explorar productos</a>
                </div>`;
            if (botonConfirmar) botonConfirmar.disabled = true;
            actualizarTotales(0);
            actualizarBadge();
            return;
        }

        if (botonConfirmar) botonConfirmar.disabled = false;
        contenedor.innerHTML = items.map(item => `
            <div class="product-item d-flex align-items-center justify-content-between gap-3 mb-3">
                <div class="d-flex align-items-center gap-3">
                    <div class="product-icon"><i class="bi ${esc(item.icono || "bi-box-seam")}"></i></div>
                    <div class="product-info">
                        <strong class="d-block">${esc(item.nombre)}</strong>
                        <small class="text-muted">Mensual</small>
                        <div class="d-flex align-items-center gap-2 mt-1">
                            <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2" data-accion="menos" data-id="${item.productoId}" aria-label="Disminuir cantidad">−</button>
                            <span class="small fw-semibold">${item.cantidad}</span>
                            <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2" data-accion="mas" data-id="${item.productoId}" aria-label="Aumentar cantidad">+</button>
                            <button type="button" class="btn btn-sm text-danger p-0 ms-2" data-accion="quitar" data-id="${item.productoId}" title="Eliminar">
                                <i class="bi bi-trash"></i>
                            </button>
                        </div>
                    </div>
                </div>
                <strong>${money(Number(item.precio) * item.cantidad)}</strong>
            </div>`).join("");

        actualizarTotales(Number(carritoActual.subtotal || 0));
        actualizarBadge();
    }

    async function cargarCarrito() {
        carritoActual = await AutoFlowApi.get("/api/carrito");
        renderizar();
    }

    async function actualizarCantidad(productoId, cantidad) {
        try {
            carritoActual = await AutoFlowApi.put(`/api/carrito/items/${productoId}`, { cantidad });
            renderizar();
        } catch (error) {
            mostrarAlerta(esc(error.message || "No se pudo actualizar la cantidad."));
        }
    }

    if (contenedor) {
        contenedor.addEventListener("click", async evento => {
            const boton = evento.target.closest("button[data-accion]");
            if (!boton) return;
            const productoId = Number(boton.dataset.id);
            const item = carritoActual.items.find(i => i.productoId === productoId);
            if (!item) return;

            boton.disabled = true;
            try {
                if (boton.dataset.accion === "quitar" || (boton.dataset.accion === "menos" && item.cantidad <= 1)) {
                    carritoActual = await AutoFlowApi.del(`/api/carrito/items/${productoId}`);
                    renderizar();
                } else {
                    const nuevaCantidad = item.cantidad + (boton.dataset.accion === "mas" ? 1 : -1);
                    await actualizarCantidad(productoId, nuevaCantidad);
                }
            } catch (error) {
                mostrarAlerta(esc(error.message || "No se pudo modificar el carrito."));
                boton.disabled = false;
            }
        });
    }

    const botonCupon = document.getElementById("apply-coupon-btn");
    botonCupon?.addEventListener("click", async () => {
        const codigo = document.getElementById("coupon-input").value.trim().toUpperCase();
        const mensaje = document.getElementById("coupon-message");
        descuentoPorcentaje = 0;
        cuponAplicado = null;
        if (!codigo) {
            mensaje.className = "d-block mb-3 text-danger";
            mensaje.textContent = "Escribe un código.";
            actualizarTotales(Number(carritoActual.subtotal || 0));
            return;
        }
        try {
            const cupon = await AutoFlowApi.get(`/api/cupones/${encodeURIComponent(codigo)}`);
            descuentoPorcentaje = Number(cupon.porcentaje);
            cuponAplicado = cupon.codigo;
            mensaje.className = "d-block mb-3 text-success";
            mensaje.textContent = `Cupón aplicado: ${descuentoPorcentaje}% de descuento.`;
        } catch (error) {
            mensaje.className = "d-block mb-3 text-danger";
            mensaje.textContent = error.status === 404 ? "Código no válido." : "No se pudo validar el cupón.";
        }
        actualizarTotales(Number(carritoActual.subtotal || 0));
    });

    document.querySelectorAll(".payment-option").forEach(boton => {
        boton.addEventListener("click", () => {
            document.querySelectorAll(".payment-option").forEach(item => item.classList.remove("active"));
            boton.classList.add("active");
        });
    });

    const campos = {
        nombre: document.getElementById("billing-nombre"),
        email: document.getElementById("billing-email"),
        usoCfdi: document.getElementById("billing-cfdi"),
        ciudad: document.getElementById("billing-ciudad"),
        codigoPostal: document.getElementById("billing-cp")
    };
    campos.codigoPostal?.addEventListener("input", () => {
        campos.codigoPostal.value = campos.codigoPostal.value.replace(/\D/g, "").slice(0, 5);
    });

    const reglas = {
        nombre: valor => valor.length >= 3,
        email: valor => /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(valor),
        usoCfdi: valor => valor !== "",
        ciudad: valor => valor.length >= 2,
        codigoPostal: valor => /^[0-9]{5}$/.test(valor)
    };

    function validarFacturacion() {
        let primeroInvalido = null;
        Object.entries(campos).forEach(([clave, campo]) => {
            const valido = reglas[clave](campo.value.trim());
            campo.classList.toggle("is-invalid", !valido);
            campo.classList.toggle("is-valid", valido);
            if (!valido && !primeroInvalido) primeroInvalido = campo;
        });
        primeroInvalido?.focus();
        return !primeroInvalido;
    }

    try {
        const sesion = await AutoFlowApi.obtenerSesion();
        if (sesion) {
            if (campos.nombre && !campos.nombre.value) campos.nombre.value = sesion.nombreCompleto || "";
            if (campos.email && !campos.email.value) campos.email.value = sesion.email || "";
        }
        await cargarCarrito();
    } catch (error) {
        console.error("No se pudo cargar el carrito:", error);
        mostrarAlerta(esc(error.message || "No se pudo consultar el carrito."));
    }

    botonConfirmar?.addEventListener("click", async () => {
        if (!carritoActual.items?.length) return;
        const sesion = await AutoFlowApi.obtenerSesion().catch(() => null);
        if (!sesion) {
            window.location.href = "/html/login.html?volver=carrito";
            return;
        }
        if (!validarFacturacion()) {
            mostrarAlerta("Revisa los datos de facturación marcados en rojo.");
            return;
        }

        const metodoActivo = document.querySelector(".payment-option.active");
        const pedido = {
            facturacion: {
                nombre: campos.nombre.value.trim(),
                email: campos.email.value.trim(),
                usoCfdi: campos.usoCfdi.value,
                calle: null,
                ciudad: campos.ciudad.value.trim(),
                codigoPostal: campos.codigoPostal.value.trim()
            },
            metodoPago: METODOS[metodoActivo?.dataset.method || "card"] || "TARJETA",
            codigoCupon: cuponAplicado
        };

        botonConfirmar.disabled = true;
        try {
            const resultado = await AutoFlowApi.post("/api/pedidos", pedido);
            await cargarCarrito();
            descuentoPorcentaje = 0;
            cuponAplicado = null;
            document.getElementById("coupon-message").textContent = "";
            document.getElementById("coupon-input").value = "";
            Object.values(campos).forEach(campo => campo.classList.remove("is-valid"));
            mostrarAlerta(
                `<strong>Pedido de demostración registrado.</strong> Pedido #${resultado.id} por ${money(resultado.total)} MXN. No se realizó ningún cobro real.`,
                "success"
            );
        } catch (error) {
            if (error.status === 401) {
                window.location.href = "/html/login.html?volver=carrito";
                return;
            }
            mostrarAlerta(esc(error.message || "No se pudo registrar el pedido de demostración."));
        } finally {
            botonConfirmar.disabled = carritoActual.items.length === 0;
        }
    });
});
