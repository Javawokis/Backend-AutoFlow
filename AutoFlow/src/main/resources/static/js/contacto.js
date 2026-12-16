document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("contact-form");
    const alertContainer = document.getElementById("contact-alert-container");

    if (!form) return;

    const inputNombre = document.getElementById("nombre");
    const inputEmail = document.getElementById("email");
    const inputComercio = document.getElementById("comercio");
    const selectAyuda = document.getElementById("ayuda");
    const inputMensaje = document.getElementById("mensaje");
    const checkPrivacidad = document.getElementById("privacyCheck");

    // Validar un campo individual y aplicar clases de Bootstrap (is-valid / is-invalid)
    const validarCampo = (campo) => {
        let esValido = false;

        if (campo === inputNombre) {
            // Al menos 3 letras, sin contar espacios extremos
            esValido = campo.value.trim().length >= 3;
        } else if (campo === inputEmail) {
            // Exige formato completo: texto@dominio.ext
            esValido = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(campo.value.trim());
        } else if (campo === selectAyuda) {
            // Exige que haya elegido una opción distinta a la vacía
            esValido = campo.value !== "";
        } else if (campo === inputMensaje) {
            // Exige al menos 10 caracteres reales (evita solo espacios)
            esValido = campo.value.trim().length >= 10;
        } else if (campo === checkPrivacidad) {
            // Exige que el checkbox esté marcado
            esValido = campo.checked;
        }

        campo.classList.toggle("is-invalid", !esValido);
        campo.classList.toggle("is-valid", esValido);
        return esValido;
    };

    const camposObligatorios = [inputNombre, inputEmail, selectAyuda, inputMensaje, checkPrivacidad];

    // Validar en tiempo real al salir o modificar cada campo
    camposObligatorios.forEach((campo) => {
        const evento = (campo === selectAyuda || campo === checkPrivacidad) ? "change" : "input";

        campo.addEventListener("blur", () => validarCampo(campo));
        campo.addEventListener(evento, () => {
            if (campo.classList.contains("is-invalid") || campo.classList.contains("is-valid")) {
                validarCampo(campo);
            }
        });
    });

    // Validar todo al intentar enviar
    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        alertContainer.innerHTML = "";

        const resultados = camposObligatorios.map((campo) => validarCampo(campo));
        const todoCorrecto = resultados.every(Boolean);

        if (!todoCorrecto) {
            alertContainer.innerHTML = `
                <div class="alert alert-danger alert-dismissible fade show py-2 small" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>
                    Por favor completa correctamente todos los campos obligatorios y acepta el aviso de privacidad.
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
                </div>`;

            const primerError = camposObligatorios.find((c) => c.classList.contains("is-invalid"));
            if (primerError) primerError.focus();
            return;
        }

        // Enviar el mensaje: POST /api/contacto (el motivo va en mayúsculas: PLANES, SOPORTE...)
        const datos = {
            nombre: inputNombre.value.trim(),
            email: inputEmail.value.trim().toLowerCase(),
            nombreComercio: inputComercio ? inputComercio.value.trim() : "",
            motivo: selectAyuda.value.toUpperCase(),
            mensaje: inputMensaje.value.trim()
        };

        const botonEnviar = form.querySelector('button[type="submit"]');
        if (botonEnviar) botonEnviar.disabled = true;
        try {
            await AutoFlowApi.post("/api/contacto", datos);
        } catch (error) {
            console.error("Error al enviar el mensaje:", error);
            alertContainer.innerHTML = `
                <div class="alert alert-danger alert-dismissible fade show py-2 small" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>
                    ${AutoFlowApi.escapar(error.message || "No se pudo enviar tu mensaje. Intenta de nuevo.")}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
                </div>`;
            return;
        } finally {
            if (botonEnviar) botonEnviar.disabled = false;
        }

        // Mostrar confirmación
        alertContainer.innerHTML = `
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i>
                <strong>¡Mensaje enviado!</strong> Nuestro equipo te responderá en menos de un día hábil.
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
            </div>`;

        // Limpiar formulario y estados visuales
        form.reset();
        camposObligatorios.forEach((c) => c.classList.remove("is-valid", "is-invalid"));
    });
});
