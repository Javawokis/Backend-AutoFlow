document.addEventListener("DOMContentLoaded", async () => {
    try {
        const sesion = await AutoFlowApi.obtenerSesion();
        if (sesion) {
            window.location.replace(sesion.rol === "ADMIN" ? "/html/administracion-productos.html" : "/html/mis-pedidos.html");
            return;
        }
    } catch (error) {
        console.error("No se pudo comprobar la sesión activa:", error);
    }

    const form = document.getElementById("formRegistro");
    if (!form) return;

    const inputNombre = document.getElementById("nombreCompleto");
    const inputTelefono = document.getElementById("telefono");
    const inputEmail = document.getElementById("email");
    const inputPassword = document.getElementById("password");
    const inputConfirmar = document.getElementById("confirmarPassword");

    // Usar validación personalizada con Bootstrap
    form.setAttribute("novalidate", "");

    // Función auxiliar para alternar visibilidad de contraseñas
    const configurarBotonOjo = (idBoton, inputCampo) => {
        const boton = document.getElementById(idBoton);
        if (!boton || !inputCampo) return;

        boton.addEventListener("click", () => {
            const mostrar = inputCampo.type === "password";
            inputCampo.type = mostrar ? "text" : "password";

            const icono = boton.querySelector("i");
            if (icono) {
                icono.classList.toggle("fa-eye", mostrar);
                icono.classList.toggle("fa-eye-slash", !mostrar);
            }
        });
    };

    configurarBotonOjo("btnVerPassword", inputPassword);
    configurarBotonOjo("btnVerConfirmar", inputConfirmar);

    // Restringir teléfono a solo números mientras escribe
    inputTelefono.addEventListener("input", () => {
        inputTelefono.value = inputTelefono.value.replace(/\D/g, "").slice(0, 10);
    });

    // Validación individual de cada campo
    const validarCampo = (campo) => {
        const valor = campo.value.trim();
        let esValido = false;

        if (campo === inputNombre) {
            esValido = valor.length >= 3;
        } else if (campo === inputTelefono) {
            esValido = /^[0-9]{10}$/.test(valor);
        } else if (campo === inputEmail) {
            esValido = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(valor);
        } else if (campo === inputPassword) {
            // Mismos requisitos que en login.js: mínimo 8 caracteres, 1 letra y 1 número
            esValido =
                campo.value.length >= 8 &&
                /[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]/.test(campo.value) &&
                /[0-9]/.test(campo.value);
        } else if (campo === inputConfirmar) {
            esValido = campo.value.length >= 8 && campo.value === inputPassword.value;
        }

        campo.classList.toggle("is-invalid", !esValido);
        campo.classList.toggle("is-valid", esValido);
        return esValido;
    };

    const campos = [inputNombre, inputTelefono, inputEmail, inputPassword, inputConfirmar];

    campos.forEach((campo) => {
        campo.addEventListener("blur", () => validarCampo(campo));
        campo.addEventListener("input", () => {
            if (campo.classList.contains("is-invalid") || campo.classList.contains("is-valid")) {
                validarCampo(campo);
            }
            // Si edita la contraseña principal, revalidar la confirmación si ya tiene texto
            if (campo === inputPassword && inputConfirmar.value.length > 0) {
                validarCampo(inputConfirmar);
            }
        });
    });

    // Muestra un error del servidor en el campo correspondiente
    const marcarError = (campo, mensaje) => {
        if (!campo) return;
        campo.classList.remove("is-valid");
        campo.classList.add("is-invalid");
        const feedback = campo.parentElement.querySelector(".invalid-feedback");
        if (feedback && mensaje) feedback.textContent = mensaje;
    };

    const camposPorNombre = {
        nombreCompleto: inputNombre,
        telefono: inputTelefono,
        email: inputEmail,
        password: inputPassword
    };

    const botonEnviar = form.querySelector('button[type="submit"]');

    // Procesar el registro al enviar: POST /api/auth/registro
    form.addEventListener("submit", async (evento) => {
        evento.preventDefault();

        const resultados = campos.map((campo) => validarCampo(campo));
        const todoValido = resultados.every(Boolean);

        if (!todoValido) {
            const primerInvalido = campos.find((c) => c.classList.contains("is-invalid"));
            if (primerInvalido) primerInvalido.focus();
            return;
        }

        const datos = {
            nombreCompleto: inputNombre.value.trim(),
            telefono: inputTelefono.value.trim(),
            email: inputEmail.value.trim().toLowerCase(),
            password: inputPassword.value
        };

        if (botonEnviar) botonEnviar.disabled = true;
        try {
            await AutoFlowApi.post("/api/auth/registro", datos);
            alert("¡Cuenta creada con éxito! Ahora puedes iniciar sesión.");
            window.location.href = "/html/login.html";
        } catch (error) {
            if (error.status === 409) {
                marcarError(inputEmail, "Este correo electrónico ya está registrado.");
                inputEmail.focus();
            } else if (error.status === 400 && Object.keys(error.errores).length) {
                Object.entries(error.errores).forEach(([campo, mensaje]) =>
                    marcarError(camposPorNombre[campo], mensaje));
            } else {
                console.error("Error al registrar:", error);
                alert(error.message || "Ocurrió un error al crear tu cuenta. Intenta nuevamente.");
            }
        } finally {
            if (botonEnviar) botonEnviar.disabled = false;
        }
    });
});
