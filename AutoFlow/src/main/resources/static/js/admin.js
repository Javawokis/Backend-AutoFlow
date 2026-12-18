document.addEventListener("DOMContentLoaded", async () => {
    const alertas = document.getElementById("admin-alerts");
    const $ = id => document.getElementById(id);
    let productos = [];
    let pedidos = [];
    let mensajes = [];
    let usuarios = [];
    let administradorActual = null;

    const money = AutoFlowApi.dinero;
    const esc = AutoFlowApi.escapar;
    const aviso = (texto, tipo = "success") => {
        alertas.innerHTML = `<div class="alert alert-${tipo} alert-dismissible fade show" role="alert">${esc(texto)}<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>`;
    };

    try {
        const usuario = await AutoFlowApi.obtenerSesion();
        if (!usuario) {
            window.location.replace("/html/login.html?volver=admin");
            return;
        }
        if (usuario.rol !== "ADMIN") {
            window.location.replace("/");
            return;
        }
        administradorActual = usuario;
        await Promise.all([cargarProductos(), cargarPedidos(), cargarMensajes(), cargarUsuarios()]);
    } catch (error) {
        console.error(error);
        aviso(error.message || "No se pudo cargar el panel.", "danger");
    }

    async function cargarProductos() {
        const pagina = await AutoFlowApi.get("/api/admin/productos?page=0&size=50");
        productos = pagina.contenido || [];
        $("stat-products").textContent = pagina.totalElementos ?? productos.length;
        $("products-table").innerHTML = productos.length ? productos.map(p => `
            <tr>
                <td><strong>${esc(p.nombre)}</strong><div class="small text-muted">${esc(p.descripcion)}</div></td>
                <td>${p.tipo === "PLAN" ? "Plan" : "Módulo"}</td>
                <td>${money(p.precio)}</td>
                <td><span class="badge ${p.activo ? "text-bg-success" : "text-bg-secondary"}">${p.activo ? "Activo" : "Inactivo"}</span></td>
                <td class="text-end text-nowrap">
                    <button class="btn btn-sm btn-outline-primary" data-edit-product="${p.id}"><i class="bi bi-pencil"></i> Editar</button>
                    <button class="btn btn-sm btn-outline-danger" data-delete-product="${p.id}"><i class="bi bi-trash"></i></button>
                </td>
            </tr>`).join("") : '<tr><td colspan="5" class="text-center py-4 text-muted">No hay productos registrados.</td></tr>';
    }

    async function cargarPedidos() {
        const pagina = await AutoFlowApi.get("/api/admin/pedidos?page=0&size=50");
        pedidos = pagina.contenido || [];
        // Los indicadores se calculan en MySQL sobre todos los pedidos, no solo sobre esta página de 50.
        const resumen = await AutoFlowApi.get("/api/admin/pedidos/resumen");
        $("stat-orders").textContent = resumen.totalPedidos;
        $("stat-sales").textContent = money(resumen.importeTotal);
        $("orders-table").innerHTML = pedidos.length ? pedidos.map(p => `
            <tr>
                <td>#${p.id}</td>
                <td>${esc(p.clienteEmail || "—")}</td>
                <td>${new Date(p.fecha).toLocaleString("es-MX")}</td>
                <td><span class="badge text-bg-info">${esc(p.estado)}</span></td>
                <td>${money(p.total)}</td>
                <td><button class="btn btn-sm btn-outline-secondary" data-order-detail="${p.id}">Ver ${p.detalles?.length || 0} artículos</button></td>
            </tr>
            <tr class="d-none" id="order-detail-${p.id}"><td colspan="6"><ul class="mb-0">${(p.detalles || []).map(d => `<li>${esc(d.nombre)} × ${d.cantidad} — ${money(d.importe)}</li>`).join("")}</ul></td></tr>`).join("") : '<tr><td colspan="6" class="text-center py-4 text-muted">Todavía no hay pedidos.</td></tr>';
    }


    async function cargarUsuarios() {
        const pagina = await AutoFlowApi.get("/api/admin/usuarios?page=0&size=50");
        usuarios = pagina.contenido || [];
        $("stat-users").textContent = pagina.totalElementos ?? usuarios.length;
        $("users-table").innerHTML = usuarios.length ? usuarios.map(u => `
            <tr>
                <td><strong>${esc(u.nombreCompleto)}</strong><div class="small text-muted">#${u.id}</div></td>
                <td>${esc(u.email)}</td>
                <td>${esc(u.telefono)}</td>
                <td><span class="badge ${u.rol === "ADMIN" ? "text-bg-dark" : "text-bg-secondary"}">${esc(u.rol)}</span></td>
                <td><span class="badge ${u.activo ? "text-bg-success" : "text-bg-secondary"}">${u.activo ? "Activo" : "Inactivo"}</span></td>
                <td class="text-end"><button class="btn btn-sm ${u.activo ? "btn-outline-danger" : "btn-outline-success"}" data-user-toggle="${u.id}" data-active="${u.activo}" ${u.id === administradorActual?.id ? "disabled title=\"No puedes desactivar tu propia cuenta\"" : ""}>${u.activo ? "Desactivar" : "Activar"}</button></td>
            </tr>`).join("") : '<tr><td colspan="6" class="text-center py-4 text-muted">No hay usuarios registrados.</td></tr>';
    }

    async function cargarMensajes() {
        const pagina = await AutoFlowApi.get("/api/admin/mensajes?page=0&size=50");
        mensajes = pagina.contenido || [];
        const pendientes = mensajes.filter(m => !m.atendido).length;
        $("stat-messages").textContent = pendientes;
        $("messages-list").innerHTML = mensajes.length ? mensajes.map(m => `
            <article class="card border-0 shadow-sm"><div class="card-body">
                <div class="d-flex flex-column flex-md-row justify-content-between gap-2">
                    <div><h3 class="h6 mb-1">${esc(m.nombre)} <span class="text-muted fw-normal">· ${esc(m.email)}</span></h3><div class="small text-muted">${esc(m.motivo)} · ${new Date(m.fecha).toLocaleString("es-MX")}${m.nombreComercio ? ` · ${esc(m.nombreComercio)}` : ""}</div></div>
                    <button class="btn btn-sm ${m.atendido ? "btn-outline-secondary" : "btn-outline-success"}" data-message-toggle="${m.id}" data-attended="${m.atendido}">${m.atendido ? "Marcar pendiente" : "Marcar atendido"}</button>
                </div>
                <p class="mb-0 mt-3">${esc(m.mensaje)}</p>
            </div></article>`).join("") : '<p class="text-muted">No hay mensajes de contacto.</p>';
    }

    function abrirFormulario(producto = null) {
        $("product-form-card").hidden = false;
        $("product-form-title").textContent = producto ? `Editar producto #${producto.id}` : "Nuevo producto";
        $("product-id").value = producto?.id || "";
        $("product-name").value = producto?.nombre || "";
        $("product-type").value = producto?.tipo || "PLAN";
        $("product-description").value = producto?.descripcion || "";
        $("product-price").value = producto?.precio ?? "";
        $("product-icon").value = producto?.icono || "";
        $("product-tag").value = producto?.etiqueta || "";
        $("product-features").value = (producto?.caracteristicas || []).join("\n");
        $("product-featured").checked = Boolean(producto?.destacado);
        $("product-active").checked = producto ? Boolean(producto.activo) : true;
        $("product-form-card").scrollIntoView({ behavior: "smooth", block: "start" });
    }

    function cerrarFormulario() {
        $("product-form").reset();
        $("product-id").value = "";
        $("product-form-card").hidden = true;
    }

    $("new-product").addEventListener("click", () => abrirFormulario());
    $("close-product-form").addEventListener("click", cerrarFormulario);
    $("cancel-product").addEventListener("click", cerrarFormulario);

    $("product-form").addEventListener("submit", async event => {
        event.preventDefault();
        const id = $("product-id").value;
        const body = {
            nombre: $("product-name").value.trim(),
            descripcion: $("product-description").value.trim(),
            tipo: $("product-type").value,
            precio: Number($("product-price").value),
            icono: $("product-icon").value.trim() || null,
            etiqueta: $("product-tag").value.trim() || null,
            destacado: $("product-featured").checked,
            activo: $("product-active").checked,
            caracteristicas: $("product-features").value.split("\n").map(v => v.trim()).filter(Boolean)
        };
        const boton = $("save-product");
        boton.disabled = true;
        try {
            if (id) await AutoFlowApi.put(`/api/admin/productos/${id}`, body);
            else await AutoFlowApi.post("/api/admin/productos", body);
            cerrarFormulario();
            await cargarProductos();
            aviso(id ? "Producto actualizado." : "Producto creado.");
        } catch (error) {
            aviso(error.message || "No se pudo guardar el producto.", "danger");
        } finally {
            boton.disabled = false;
        }
    });

    document.addEventListener("click", async event => {
        const editar = event.target.closest("[data-edit-product]");
        const eliminar = event.target.closest("[data-delete-product]");
        const detallePedido = event.target.closest("[data-order-detail]");
        const toggleMensaje = event.target.closest("[data-message-toggle]");
        const toggleUsuario = event.target.closest("[data-user-toggle]");

        if (editar) {
            abrirFormulario(productos.find(p => p.id === Number(editar.dataset.editProduct)));
        }
        if (eliminar) {
            const id = Number(eliminar.dataset.deleteProduct);
            if (!confirm("¿Eliminar este producto? Si ya tiene pedidos, tendrás que desactivarlo en lugar de eliminarlo.")) return;
            try {
                await AutoFlowApi.del(`/api/admin/productos/${id}`);
                await cargarProductos();
                aviso("Producto eliminado.");
            } catch (error) {
                aviso(error.message || "No se pudo eliminar. Puedes desactivar el producto si ya tiene ventas.", "warning");
            }
        }
        if (detallePedido) {
            $(`order-detail-${detallePedido.dataset.orderDetail}`).classList.toggle("d-none");
        }
        if (toggleMensaje) {
            const id = Number(toggleMensaje.dataset.messageToggle);
            const atendido = toggleMensaje.dataset.attended !== "true";
            try {
                await AutoFlowApi.patch(`/api/admin/mensajes/${id}/atendido?valor=${atendido}`);
                await cargarMensajes();
                aviso("Estado del mensaje actualizado.");
            } catch (error) {
                aviso(error.message || "No se pudo actualizar el mensaje.", "danger");
            }
        }

        if (toggleUsuario) {
            const id = Number(toggleUsuario.dataset.userToggle);
            const activo = toggleUsuario.dataset.active !== "true";
            const accion = activo ? "activar" : "desactivar";
            if (!confirm(`¿Deseas ${accion} esta cuenta?`)) return;
            try {
                await AutoFlowApi.patch(`/api/admin/usuarios/${id}/activo?valor=${activo}`);
                await cargarUsuarios();
                aviso(`Cuenta ${activo ? "activada" : "desactivada"}.`);
            } catch (error) {
                aviso(error.message || "No se pudo cambiar el estado de la cuenta.", "warning");
            }
        }
    });
});

// Si la sesión caduca mientras el panel está abierto, vuelve a pedir autenticación.
document.addEventListener("autoflow:sesion-no-activa", () => {
    window.location.replace("/html/login.html?volver=admin");
});

// Si el navegador restaura esta página desde bfcache, vuelve a validar el rol en el servidor.
window.addEventListener("pageshow", async evento => {
    if (!evento.persisted) return;
    try {
        const usuario = await AutoFlowApi.obtenerSesion(true);
        if (!usuario || usuario.rol !== "ADMIN") window.location.replace("/");
    } catch {
        window.location.replace("/");
    }
});
