/**
 * Cliente de la API de AutoFlow.
 * El front y el backend están en el mismo origen, así que la cookie de sesión (JSESSIONID)
 * viaja sola en cada petición. El JavaScript no puede leerla (HttpOnly): para saber quién
 * inició sesión se llama a GET /api/auth/me. CSRF está desactivado (decisión del equipo).
 */
(function () {
    class ApiError extends Error {
        constructor(status, data) {
            super((data && data.mensaje) || `Error ${status}`);
            this.status = status;
            this.data = data || {};
            this.errores = (data && data.errores) || {};
        }
    }

    let sesionPromesa = null;

    async function request(ruta, { method = "GET", body } = {}) {
        const verbo = method.toUpperCase();
        const opciones = {
            method: verbo,
            credentials: "same-origin",
            cache: "no-store",
            headers: { Accept: "application/json" }
        };

        if (body !== undefined) {
            opciones.headers["Content-Type"] = "application/json";
            opciones.body = JSON.stringify(body);
        }

        let respuesta;
        try {
            respuesta = await fetch(ruta, opciones);
        } catch {
            throw new ApiError(0, { mensaje: "No hay conexión con el servidor." });
        }

        const texto = await respuesta.text();
        let data = null;
        if (texto) {
            try { data = JSON.parse(texto); } catch { data = null; }
        }
        if (!respuesta.ok) {
            if (respuesta.status === 401) {
                sesionPromesa = null;
                // La sesión HTTP pudo caducar; actualiza el menú compartido sin recargar la página.
                document.dispatchEvent(new CustomEvent("autoflow:sesion-no-activa"));
            }
            throw new ApiError(respuesta.status, data);
        }
        return data;
    }

    window.AutoFlowApi = {
        ApiError,
        get: ruta => request(ruta),
        post: (ruta, body) => request(ruta, { method: "POST", body }),
        put: (ruta, body) => request(ruta, { method: "PUT", body }),
        patch: (ruta, body) => request(ruta, { method: "PATCH", body }),
        del: ruta => request(ruta, { method: "DELETE" }),

        /** Usuario con sesión ({id, nombreCompleto, email, telefono, rol}) o null; forzar = volver a preguntar. */
        obtenerSesion(forzar = false) {
            if (forzar) sesionPromesa = null;
            if (!sesionPromesa) {
                sesionPromesa = request("/api/auth/me").catch(error => {
                    if (error.status === 401) return null;
                    throw error;
                });
            }
            return sesionPromesa;
        },

        /** Olvida el usuario guardado en memoria (por ejemplo, después del login). */
        invalidarSesionLocal() {
            sesionPromesa = null;
        },

        /** POST /api/auth/logout: el servidor invalida la sesión y borra la cookie. */
        async cerrarSesion() {
            try {
                await request("/api/auth/logout", { method: "POST" });
            } finally {
                sesionPromesa = null;
            }
        },

        /** Formatea dinero en pesos mexicanos. */
        dinero(valor) {
            return "$" + Number(valor || 0).toLocaleString("es-MX", {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        },

        /** Escapa texto antes de insertarlo como HTML. */
        escapar(valor) {
            return String(valor ?? "").replace(/[&<>"']/g, c => ({
                "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
            }[c]));
        }
    };
})();
