// Header y footer compartidos: se cargan en cada página con data-include y se ajustan a la sesión.
async function incluirComponente(contenedor) {
    const ruta = contenedor.dataset.include;
    try {
        const respuesta = await fetch(ruta, { cache: "no-store" });
        if (!respuesta.ok) throw new Error(`No se pudo cargar ${ruta} (${respuesta.status})`);
        contenedor.outerHTML = await respuesta.text();
    } catch (error) {
        console.error(error);
        contenedor.innerHTML = "";
    }
}

function marcarEnlaceActivo() {
    const rutaActual = location.pathname === "/index.html" ? "/" : location.pathname;
    document.querySelectorAll("#header .nav-link").forEach(enlace => {
        const esActivo = enlace.getAttribute("href") === rutaActual;
        enlace.classList.toggle("active", esActivo);
        if (esActivo) enlace.setAttribute("aria-current", "page");
        else enlace.removeAttribute("aria-current");
    });
}

// Contador del carrito en el header: el total de piezas lo da GET /api/carrito.
async function actualizarBadgeCarrito() {
    try {
        const carrito = await AutoFlowApi.get("/api/carrito");
        const badge = document.querySelector(".badge-carrito");
        if (badge) badge.textContent = carrito.totalItems ?? 0;
    } catch (error) {
        console.error("No se pudo consultar el carrito:", error);
    }
}

// Con sesión: oculta Iniciar sesión y Crear cuenta; muestra Mi cuenta, Cerrar sesión y Mis pedidos o Administración según el rol.
function mostrarSesion(sesion) {
    const login = document.getElementById("nav-login-link");
    const registro = document.getElementById("nav-register-link");
    const usuario = document.getElementById("nav-user-link");
    const pedidos = document.getElementById("nav-orders-link");
    const admin = document.getElementById("nav-admin-link");
    const salir = document.getElementById("nav-logout-button");
    const footerLogin = document.getElementById("footer-login-link");
    const footerPedidos = document.getElementById("footer-orders-link");
    const footerAdmin = document.getElementById("footer-admin-link");

    if (!sesion) return;
    const esAdmin = sesion.rol === "ADMIN";
    const nombre = AutoFlowApi.escapar((sesion.nombreCompleto || "Mi cuenta").split(" ")[0]);

    login?.classList.add("d-none");
    registro?.classList.add("d-none");
    if (usuario) {
        usuario.textContent = nombre;
        usuario.href = esAdmin ? "/html/administracion-productos.html" : "/html/mis-pedidos.html";
        usuario.classList.remove("d-none");
    }
    salir?.classList.remove("d-none");
    if (esAdmin) {
        admin?.classList.remove("d-none");
        footerAdmin?.classList.remove("d-none");
    } else {
        pedidos?.classList.remove("d-none");
        footerPedidos?.classList.remove("d-none");
    }
    footerLogin?.classList.add("d-none");

    salir?.addEventListener("click", async () => {
        salir.disabled = true;
        try {
            await AutoFlowApi.cerrarSesion();
            window.location.replace("/");
        } catch (error) {
            console.error("No se pudo cerrar la sesión:", error);
            salir.disabled = false;
            alert("No se pudo cerrar la sesión. Intenta nuevamente.");
        }
    });
}


// Sin sesión (o si caducó): vuelve a mostrar los enlaces de visitante.
function mostrarVisitante() {
    ["nav-login-link", "nav-register-link", "footer-login-link"].forEach(id => {
        document.getElementById(id)?.classList.remove("d-none");
    });
    ["nav-user-link", "nav-orders-link", "nav-admin-link", "nav-logout-button",
        "footer-orders-link", "footer-admin-link"].forEach(id => {
        document.getElementById(id)?.classList.add("d-none");
    });
}

document.addEventListener("autoflow:sesion-no-activa", mostrarVisitante);

document.addEventListener("DOMContentLoaded", async () => {
    await Promise.all([...document.querySelectorAll("[data-include]")].map(incluirComponente));
    marcarEnlaceActivo();

    const [sesion] = await Promise.all([
        AutoFlowApi.obtenerSesion().catch(error => {
            console.error("No se pudo consultar la sesión:", error);
            return null;
        }),
        actualizarBadgeCarrito()
    ]);
    mostrarSesion(sesion);
});
