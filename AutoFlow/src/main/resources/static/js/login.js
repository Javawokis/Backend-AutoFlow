document.addEventListener("DOMContentLoaded", async () => {
    const formulario = document.getElementById("login-form");
    const campoCorreo = document.getElementById("login-email");
    const campoPassword = document.getElementById("login-password");
    const contenedorAlertas = document.getElementById("login-alert-container");
    const botonMostrarPassword = document.getElementById("toggle-password");
    const iconoPassword = document.getElementById("toggle-password-icon");
    if (!formulario) return;

    const destinoUsuario = usuario => usuario.rol === "ADMIN"
        ? "/html/administracion-productos.html"
        : "/html/mis-pedidos.html";

    try {
        const sesionExistente = await AutoFlowApi.obtenerSesion();
        if (sesionExistente) {
            window.location.replace(destinoUsuario(sesionExistente));
            return;
        }
    } catch (error) {
        console.error("No se pudo comprobar la sesión activa:", error);
    }

    const mostrarAlerta = (mensaje, tipo = "danger") => {
        contenedorAlertas.innerHTML = `
            <div class="alert alert-${tipo} alert-dismissible fade show" role="alert">
                ${mensaje}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
            </div>`;
    };
    const limpiarAlerta = () => { contenedorAlertas.innerHTML = ""; };

    if (new URLSearchParams(location.search).get("volver") === "carrito") {
        mostrarAlerta("Inicia sesión para confirmar tu pedido de demostración.", "info");
    }

    const validarCampo = campo => {
        const valor = campo.value.trim();
        const valido = campo === campoCorreo
            ? /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(valor)
            : campo.value.length >= 8 && /[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]/.test(campo.value) && /[0-9]/.test(campo.value);
        campo.classList.toggle("is-invalid", !valido);
        campo.classList.toggle("is-valid", valido);
        return valido;
    };

    campoCorreo.addEventListener("blur", () => validarCampo(campoCorreo));
    campoPassword.addEventListener("blur", () => validarCampo(campoPassword));
    [campoCorreo, campoPassword].forEach(campo => campo.addEventListener("input", () => {
        if (campo.classList.contains("is-invalid")) validarCampo(campo);
        limpiarAlerta();
    }));

    formulario.addEventListener("submit", async evento => {
        evento.preventDefault();
        limpiarAlerta();
        const correo = campoCorreo.value.trim().toLowerCase();
        const password = campoPassword.value;
        if (!validarCampo(campoCorreo) || !validarCampo(campoPassword)) {
            mostrarAlerta("Revisa el formato del correo y la contraseña.");
            return;
        }

        const botonEnviar = formulario.querySelector('button[type="submit"]');
        botonEnviar.disabled = true;
        try {
            const usuario = await AutoFlowApi.post("/api/auth/login", { email: correo, password });
            AutoFlowApi.invalidarSesionLocal();
            mostrarAlerta("Inicio de sesión correcto. Redirigiendo...", "success");
            const volver = new URLSearchParams(location.search).get("volver");
            const destino = volver === "carrito" ? "/html/carrito.html"
                : volver === "pedidos" ? "/html/mis-pedidos.html"
                    : volver === "admin" && usuario.rol === "ADMIN" ? "/html/administracion-productos.html"
                        : destinoUsuario(usuario);
            setTimeout(() => window.location.replace(destino), 350);
        } catch (error) {
            if (error.status === 401) {
                campoCorreo.classList.add("is-invalid");
                campoPassword.classList.add("is-invalid");
                mostrarAlerta("Correo o contraseña incorrectos.");
            } else if (error.status === 403) {
                mostrarAlerta("Tu cuenta está desactivada. Contacta a soporte.");
            } else {
                console.error("Error al iniciar sesión:", error);
                mostrarAlerta(AutoFlowApi.escapar(error.message || "No se pudo iniciar sesión. Intenta de nuevo."));
            }
            botonEnviar.disabled = false;
        }
    });

    if (botonMostrarPassword && campoPassword) {
        botonMostrarPassword.addEventListener("click", () => {
            const mostrar = campoPassword.type === "password";
            campoPassword.type = mostrar ? "text" : "password";
            iconoPassword?.classList.toggle("fa-eye", mostrar);
            iconoPassword?.classList.toggle("fa-eye-slash", !mostrar);
        });
    }
});
