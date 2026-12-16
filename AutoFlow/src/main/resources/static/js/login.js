document.addEventListener("DOMContentLoaded", () => {
    const formulario = document.getElementById("login-form");
    const campoCorreo = document.getElementById("login-email");
    const campoPassword = document.getElementById("login-password");
    const checkRecordarme = document.getElementById("remember-me");
    const contenedorAlertas = document.getElementById("login-alert-container");
    const botonMostrarPassword = document.getElementById("toggle-password");
    const iconoPassword = document.getElementById("toggle-password-icon");

    if (!formulario) return;

    // Solo "Recordarme" se queda en el navegador; la sesión vive en el servidor.
    const CLAVE_RECORDAR = "autoflowCorreoRecordado";

    const correoRecordado = localStorage.getItem(CLAVE_RECORDAR);
    if (correoRecordado && campoCorreo) {
        campoCorreo.value = correoRecordado;
        if (checkRecordarme) checkRecordarme.checked = true;
    }

    const mostrarAlerta = (mensaje, tipo = "danger") => {
        contenedorAlertas.innerHTML = `
            <div class="alert alert-${tipo} alert-dismissible fade show" role="alert">
                ${mensaje}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
            </div>
        `;
    };

    if (new URLSearchParams(location.search).get("volver") === "carrito") {
        setTimeout(() => mostrarAlerta("Inicia sesión para confirmar tu compra.", "info"), 0);
    }

    const limpiarAlerta = () => {
        contenedorAlertas.innerHTML = "";
    };

    const validarCampo = (campo) => {
        const valor = campo.value.trim();
        let valido = false;

        if (campo === campoCorreo) {
            valido = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(valor);
        } else if (campo === campoPassword) {
            valido =
                valor.length >= 8 &&
                /[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]/.test(valor) &&
                /[0-9]/.test(valor);
        }

        campo.classList.toggle("is-invalid", !valido);
        campo.classList.toggle("is-valid", valido);
        return valido;
    };

    campoCorreo.addEventListener("blur", () => validarCampo(campoCorreo));
    campoPassword.addEventListener("blur", () => validarCampo(campoPassword));

    [campoCorreo, campoPassword].forEach((campo) => {
        campo.addEventListener("input", () => {
            if (campo.classList.contains("is-invalid")) {
                validarCampo(campo);
            }
            limpiarAlerta();
        });
    });

    formulario.addEventListener("submit", async (evento) => {
        evento.preventDefault();
        limpiarAlerta();

        const correo = String(campoCorreo?.value ?? "").trim().toLowerCase();
        const password = String(campoPassword?.value ?? "");

        const correoValido = validarCampo(campoCorreo);
        const passwordValido = validarCampo(campoPassword);

        if (!correo || !password) {
            mostrarAlerta("Completa el correo electrónico y la contraseña.");
            return;
        }

        if (!correoValido || !passwordValido) {
            mostrarAlerta("Revisa el formato del correo y los requisitos de la contraseña.");
            return;
        }

        const botonEnviar = formulario.querySelector('button[type="submit"]');
        if (botonEnviar) botonEnviar.disabled = true;

        try {
            // POST /api/auth/login crea la sesión y el servidor manda la cookie JSESSIONID
            const usuario = await AutoFlowApi.post("/api/auth/login", { email: correo, password });

            if (checkRecordarme && checkRecordarme.checked) {
                localStorage.setItem(CLAVE_RECORDAR, correo);
            } else {
                localStorage.removeItem(CLAVE_RECORDAR);
            }

            mostrarAlerta("Inicio de sesión correcto. Redirigiendo...", "success");

            // Si venía del checkout, regresa al carrito
            const volver = new URLSearchParams(location.search).get("volver");
            setTimeout(() => {
                if (volver === "carrito") {
                    window.location.href = "carrito.html";
                } else {
                    window.location.href = usuario.rol === "ADMIN"
                        ? "administracion-productos.html"
                        : "productos.html";
                }
            }, 800);
        } catch (error) {
            if (error.status === 401) {
                campoCorreo.classList.add("is-invalid");
                campoPassword.classList.add("is-invalid");
                mostrarAlerta("Correo o contraseña incorrectos.");
            } else if (error.status === 403) {
                mostrarAlerta("Tu cuenta está desactivada. Contacta a soporte.");
            } else {
                console.error("Error al iniciar sesión:", error);
                mostrarAlerta(error.message || "No se pudo iniciar sesión. Intenta de nuevo.");
            }
            if (botonEnviar) botonEnviar.disabled = false;
        }
    });

    if (botonMostrarPassword && campoPassword) {
        botonMostrarPassword.addEventListener("click", () => {
            const mostrar = campoPassword.type === "password";
            campoPassword.type = mostrar ? "text" : "password";

            if (iconoPassword) {
                iconoPassword.classList.toggle("fa-eye", mostrar);
                iconoPassword.classList.toggle("fa-eye-slash", !mostrar);
            }
        });
    }
});
