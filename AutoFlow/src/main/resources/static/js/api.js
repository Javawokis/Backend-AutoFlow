/**
 * Cliente de la API de AutoFlow.
 * El front y el backend están en el mismo origen, así que la cookie de sesión (JSESSIONID)
 * viaja sola en cada petición. El JavaScript no puede leerla (HttpOnly): para saber quién
 * inició sesión se llama a GET /api/auth/me.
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

    async function request(ruta, { method = "GET", body } = {}) {
        const opciones = {
            method,
            credentials: "same-origin",
            headers: { Accept: "application/json" }
        };
        if (body !== undefined) {
            opciones.headers["Content-Type"] = "application/json";
            opciones.body = JSON.stringify(body);
        }

        let respuesta;
        try {
            respuesta = await fetch(ruta, opciones);
        } catch (e) {
            throw new ApiError(0, { mensaje: "No hay conexión con el servidor." });
        }

        const texto = await respuesta.text();
        let data = null;
        if (texto) {
            try { data = JSON.parse(texto); } catch { data = null; }
        }
        if (!respuesta.ok) throw new ApiError(respuesta.status, data);
        return data;
    }

    let sesionPromesa = null;

    window.AutoFlowApi = {
        ApiError,
        get: (ruta) => request(ruta),
        post: (ruta, body) => request(ruta, { method: "POST", body }),
        put: (ruta, body) => request(ruta, { method: "PUT", body }),
        patch: (ruta, body) => request(ruta, { method: "PATCH", body }),
        del: (ruta) => request(ruta, { method: "DELETE" }),

        /** Usuario con sesión ({id, nombreCompleto, email, telefono, rol}) o null si no hay sesión. */
        obtenerSesion() {
            if (!sesionPromesa) {
                sesionPromesa = request("/api/auth/me").catch((e) => {
                    if (e.status === 401) return null;
                    throw e;
                });
            }
            return sesionPromesa;
        },

        async cerrarSesion() {
            try { await request("/api/auth/logout", { method: "POST" }); } catch { /* ya no había sesión */ }
            sesionPromesa = null;
        },

        /** Formatea dinero en pesos mexicanos. */
        dinero(valor) {
            return "$" + Number(valor).toLocaleString("es-MX", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
        },

        /** Escapa texto antes de insertarlo como HTML. */
        escapar(valor) {
            return String(valor ?? "").replace(/[&<>"']/g, (c) => ({
                "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
            }[c]));
        }
    };
})();
