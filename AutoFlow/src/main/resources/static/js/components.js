// INICIO DE REFACTORIZACION NAV Y FOOTER
async function incluir(contenedor) {
    const ruta = contenedor.dataset.include;

    try {
        const respuesta = await fetch(ruta, { cache: "no-store" });
        if (!respuesta.ok) throw new Error(`No se pudo cargar ${ruta} (${respuesta.status})`);

        let html = await respuesta.text();

        // Detecta si la ruta actual termina dentro de la carpeta /html/archivo.html
        const enSubcarpetaHtml = /\/html\/[^/]+$/i.test(location.pathname);

        if (!enSubcarpetaHtml) {
            html = html
                .replaceAll('href="../index.html"', 'href="index.html"')
                .replaceAll('href="../html/', 'href="html/')
                .replaceAll('href="./../html/', 'href="html/')
                .replaceAll('src="../Resources/', 'src="Resources/')
                .replaceAll('src="../assets/', 'src="assets/');
        }

        contenedor.outerHTML = html;
    } catch (error) {
        console.error(error);
    }
}

function marcarEnlaceActivo() {
    const paginaActual = location.pathname.split("/").pop() || "index.html";
    document.querySelectorAll("#header .nav-link").forEach(enlace => {
        const hrefArchivo = enlace.getAttribute("href").split("/").pop();
        const esActivo = hrefArchivo === paginaActual;
        enlace.classList.toggle("active", esActivo);

        if (esActivo) enlace.setAttribute("aria-current", "page");
        else enlace.removeAttribute("aria-current");
    });
}

// Actualiza el contador del carrito en el header desde cualquier página
window.actualizarBadgeCarrito = function () {
    const cart = JSON.parse(localStorage.getItem("af_cart")) || [];
    const total = cart.reduce((acc, item) => acc + item.quantity, 0);
    const badge = document.querySelector(".badge-carrito");
    if (badge) {
        badge.textContent = total;
    }
};

document.addEventListener("DOMContentLoaded", async () => {
    // Cargar todos los componentes en paralelo y espera a que terminen de cargar
    await Promise.all([...document.querySelectorAll("[data-include]")].map(incluir));

    // Solo se ejecuta cuando el header y footer ya existen en el DOM
    marcarEnlaceActivo();
    window.actualizarBadgeCarrito();

    // La sesión vive en el servidor (cookie JSESSIONID); se consulta con GET /api/auth/me.
    let sesion = null;
    try {
        sesion = window.AutoFlowApi ? await window.AutoFlowApi.obtenerSesion() : null;
    } catch (error) {
        console.error("No se pudo consultar la sesión:", error);
    }
    const enSubcarpetaHtml = /\/html\/[^/]+$/i.test(location.pathname);
    const esAdmin = sesion && sesion.rol === "ADMIN";

    // 1. Mostrar enlace de administración en el footer SOLO si el usuario es ADMIN
    const adminLink = document.getElementById("footer-admin-link");
    if (esAdmin && adminLink) {
        adminLink.classList.remove("d-none");
    }

    // 2. Mostrar nombre del usuario y botón "Cerrar sesión" en el header si hay sesión activa
    const btnLogin = document.querySelector('#header a[href*="login.html"]');
    const btnRegistro = document.querySelector('#header a[href*="registro.html"]');

    if (sesion && btnLogin) {
        const nombreCorto = window.AutoFlowApi.escapar(sesion.nombreCompleto.split(" ")[0]);
        btnLogin.innerHTML = `<i class="fa-regular fa-user me-1"></i> ${nombreCorto}`;
        btnLogin.href = esAdmin
            ? (enSubcarpetaHtml ? "administracion-productos.html" : "html/administracion-productos.html")
            : (enSubcarpetaHtml ? "productos.html" : "html/productos.html");

        // Convertir el segundo botón (registro) en "Salir"
        if (btnRegistro) {
            btnRegistro.innerHTML = `<i class="fa-solid fa-arrow-right-from-bracket me-1"></i> Salir`;
            btnRegistro.href = "#";
            btnRegistro.addEventListener("click", async (e) => {
                e.preventDefault();
                await window.AutoFlowApi.cerrarSesion();
                window.location.href = enSubcarpetaHtml ? "login.html" : "html/login.html";
            });
        }
    }
});
