/**
 * Checkout. El carrito vive en localStorage (clave af_cart).
 * - Al cargar, actualiza nombres y precios con GET /api/productos y quita lo que ya no se vende.
 * - El cupón se valida con GET /api/cupones/{codigo}.
 * - Al pagar se manda POST /api/pedidos con productos y cantidades; el backend toma los precios
 *   de la base de datos, calcula los totales y guarda el pedido. Requiere sesión.
 */
document.addEventListener("DOMContentLoaded", () => {
    const CART_KEY = "af_cart";
    const METODOS = { card: "TARJETA", paypal: "PAYPAL", transfer: "TRANSFERENCIA" };
    let discountRate = 0;
    let cuponAplicado = null;

    const formatMoney = (num) => AutoFlowApi.dinero(num);
    const esc = AutoFlowApi.escapar;

    // Solo se aceptan renglones con id numérico (los del catálogo de la base de datos)
    const getCart = () => {
        try {
            const cart = JSON.parse(localStorage.getItem(CART_KEY)) || [];
            return cart.filter((i) => Number.isInteger(Number(i.id)) && Number(i.id) > 0 && i.quantity > 0);
        } catch {
            return [];
        }
    };

    const saveCart = (cart) => {
        localStorage.setItem(CART_KEY, JSON.stringify(cart));
        renderCart();
    };

    function updateNavbarBadge(cart) {
        const totalItems = cart.reduce((acc, item) => acc + item.quantity, 0);
        const badge = document.querySelector(".badge-carrito");
        if (badge) badge.textContent = totalItems;
    }

    const mostrarAlerta = (mensaje, tipo = "danger") => {
        const cont = document.getElementById("checkout-alert-container");
        if (!cont) return alert(mensaje);
        cont.innerHTML = `
            <div class="alert alert-${tipo} alert-dismissible fade show small" role="alert">
                ${mensaje}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
            </div>`;
    };

    function renderCart() {
        const cart = getCart();
        const container = document.getElementById("cart-items-container");
        const payBtn = document.getElementById("confirm-pay-btn");

        updateNavbarBadge(cart);
        if (!container) return;

        if (cart.length === 0) {
            container.innerHTML = `
                <div class="text-center py-4 text-muted">
                    <i class="bi bi-bag-x fs-2 d-block mb-2"></i>
                    <p class="mb-2">Aún no has agregado planes o módulos.</p>
                    <a href="productos.html" class="btn btn-sm btn-outline-primary">Explorar planes</a>
                </div>`;
            updateTotals(0);
            if (payBtn) payBtn.disabled = true;
            return;
        }

        if (payBtn) payBtn.disabled = false;
        let subtotal = 0;

        container.innerHTML = cart
            .map((item, index) => {
                const itemTotal = item.price * item.quantity;
                subtotal += itemTotal;

                return `
                <div class="product-item d-flex align-items-center justify-content-between mb-3">
                    <div class="d-flex align-items-center gap-3">
                        <div class="product-icon">
                            <i class="bi ${esc(item.icon || "bi-box-seam")}"></i>
                        </div>
                        <div class="product-info">
                            <strong class="d-block">${esc(item.name)}</strong>
                            <small class="text-muted">Mensual</small>
                            <div class="d-flex align-items-center gap-2 mt-1">
                                <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2" onclick="changeQty(${index}, -1)">-</button>
                                <span class="small fw-semibold">${item.quantity}</span>
                                <button type="button" class="btn btn-sm btn-outline-secondary py-0 px-2" onclick="changeQty(${index}, 1)">+</button>
                                <button type="button" class="btn btn-sm text-danger p-0 ms-2" onclick="removeItem(${index})" title="Eliminar">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </div>
                        </div>
                    </div>
                    <strong>${formatMoney(itemTotal)}</strong>
                </div>`;
            })
            .join("");

        updateTotals(subtotal);
    }

    // Vista previa; los totales oficiales los calcula el backend al confirmar
    function updateTotals(subtotal) {
        const discount = subtotal * discountRate;
        const taxable = subtotal - discount;
        const iva = taxable * 0.16;
        const total = taxable + iva;

        document.getElementById("cart-subtotal").textContent = formatMoney(subtotal);
        document.getElementById("cart-iva").textContent = formatMoney(iva);
        document.getElementById("cart-total").textContent = `${formatMoney(total)} MXN`;

        const discountRow = document.getElementById("discount-row");
        if (discount > 0) {
            discountRow.classList.remove("d-none");
            document.getElementById("cart-discount").textContent = `-${formatMoney(discount)}`;
        } else {
            discountRow.classList.add("d-none");
        }
    }

    window.changeQty = (index, delta) => {
        const cart = getCart();
        cart[index].quantity = Math.min(99, cart[index].quantity + delta);
        if (cart[index].quantity <= 0) cart.splice(index, 1);
        saveCart(cart);
    };

    window.removeItem = (index) => {
        const cart = getCart();
        cart.splice(index, 1);
        saveCart(cart);
    };

    // Sincroniza el carrito con el catálogo actual (precio, nombre, productos inactivos)
    async function sincronizarConCatalogo() {
        const cart = getCart();
        if (cart.length === 0) return;
        try {
            const productos = await AutoFlowApi.get("/api/productos");
            const porId = new Map(productos.map((p) => [p.id, p]));
            const quitados = [];
            const actualizado = [];
            cart.forEach((item) => {
                const p = porId.get(Number(item.id));
                if (!p) {
                    quitados.push(item.name);
                } else {
                    actualizado.push({ ...item, id: p.id, name: p.nombre, price: Number(p.precio), icon: p.icono || item.icon });
                }
            });
            saveCart(actualizado);
            if (quitados.length) {
                mostrarAlerta(`Quitamos de tu carrito productos que ya no están disponibles: ${quitados.map(esc).join(", ")}.`, "warning");
            }
        } catch (error) {
            console.error("No se pudo sincronizar el carrito:", error);
        }
    }

    // Cupón promocional: GET /api/cupones/{codigo}
    const couponBtn = document.getElementById("apply-coupon-btn");
    if (couponBtn) {
        couponBtn.addEventListener("click", async () => {
            const code = document.getElementById("coupon-input").value.trim().toUpperCase();
            const msg = document.getElementById("coupon-message");
            discountRate = 0;
            cuponAplicado = null;

            if (!code) {
                msg.className = "d-block mb-3 text-danger";
                msg.textContent = "Escribe un código.";
                renderCart();
                return;
            }

            try {
                const cupon = await AutoFlowApi.get(`/api/cupones/${encodeURIComponent(code)}`);
                discountRate = Number(cupon.porcentaje) / 100;
                cuponAplicado = cupon.codigo;
                msg.className = "d-block mb-3 text-success";
                msg.textContent = `Cupón aplicado: ${Number(cupon.porcentaje)}% de descuento.`;
            } catch (error) {
                msg.className = "d-block mb-3 text-danger";
                msg.textContent = error.status === 404 ? "Código no válido." : "No se pudo validar el cupón.";
            }
            renderCart();
        });
    }

    // Selección visual de método de pago
    document.querySelectorAll(".payment-option").forEach((btn) => {
        btn.addEventListener("click", () => {
            document.querySelectorAll(".payment-option").forEach((b) => b.classList.remove("active"));
            btn.classList.add("active");
            // Los datos de tarjeta solo aplican al pago con tarjeta
            const formPago = document.getElementById("payment-form");
            if (formPago) formPago.classList.toggle("d-none", btn.dataset.method !== "card");
        });
    });

    // Validación de los datos de facturación
    const campos = {
        nombre: document.getElementById("billing-nombre"),
        email: document.getElementById("billing-email"),
        usoCfdi: document.getElementById("billing-cfdi"),
        ciudad: document.getElementById("billing-ciudad"),
        codigoPostal: document.getElementById("billing-cp")
    };

    if (campos.codigoPostal) {
        campos.codigoPostal.addEventListener("input", () => {
            campos.codigoPostal.value = campos.codigoPostal.value.replace(/\D/g, "").slice(0, 5);
        });
    }

    const reglas = {
        nombre: (v) => v.length >= 3,
        email: (v) => /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v),
        usoCfdi: (v) => v !== "",
        ciudad: (v) => v.length >= 2,
        codigoPostal: (v) => /^[0-9]{5}$/.test(v)
    };

    function validarFacturacion() {
        let primero = null;
        Object.entries(campos).forEach(([clave, campo]) => {
            if (!campo) return;
            const ok = reglas[clave](campo.value.trim());
            campo.classList.toggle("is-invalid", !ok);
            campo.classList.toggle("is-valid", ok);
            if (!ok && !primero) primero = campo;
        });
        if (primero) primero.focus();
        return !primero;
    }

    // Confirmar compra: POST /api/pedidos
    const payBtn = document.getElementById("confirm-pay-btn");
    if (payBtn) {
        payBtn.addEventListener("click", async () => {
            const cart = getCart();
            if (cart.length === 0) return;

            const sesion = await AutoFlowApi.obtenerSesion().catch(() => null);
            if (!sesion) {
                window.location.href = "login.html?volver=carrito";
                return;
            }

            if (!validarFacturacion()) {
                mostrarAlerta("Revisa los datos de facturación marcados en rojo.");
                return;
            }

            const metodoActivo = document.querySelector(".payment-option.active");
            const pedido = {
                items: cart.map((i) => ({ productoId: Number(i.id), cantidad: i.quantity })),
                facturacion: {
                    nombre: campos.nombre.value.trim(),
                    email: campos.email.value.trim(),
                    usoCfdi: campos.usoCfdi.value,
                    calle: null,
                    ciudad: campos.ciudad.value.trim(),
                    codigoPostal: campos.codigoPostal.value.trim()
                },
                metodoPago: METODOS[metodoActivo ? metodoActivo.dataset.method : "card"] || "TARJETA",
                codigoCupon: cuponAplicado
            };

            payBtn.disabled = true;
            try {
                const resultado = await AutoFlowApi.post("/api/pedidos", pedido);
                localStorage.removeItem(CART_KEY);
                discountRate = 0;
                cuponAplicado = null;
                renderCart();
                Object.values(campos).forEach((c) => c && c.classList.remove("is-valid"));
                mostrarAlerta(
                    `<strong>¡Pago confirmado!</strong> Pedido #${resultado.id} por ${formatMoney(resultado.total)} MXN. ` +
                    `Tus soluciones de AutoFlow han sido activadas.`, "success");
            } catch (error) {
                if (error.status === 401) {
                    window.location.href = "login.html?volver=carrito";
                    return;
                }
                if (error.status === 404 || error.status === 409) {
                    await sincronizarConCatalogo();
                }
                mostrarAlerta(esc(error.message || "No se pudo completar el pago. Intenta de nuevo."));
                payBtn.disabled = getCart().length === 0;
            }
        });
    }

    renderCart();
    sincronizarConCatalogo();
    setTimeout(() => updateNavbarBadge(getCart()), 300);
});
