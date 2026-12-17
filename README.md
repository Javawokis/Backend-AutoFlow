# AutoFlow · Spring Boot (backend + front)

Tienda AutoFlow: planes y módulos de automatización por WhatsApp para PyMEs, de un solo vendedor.
Versión final del 17 de diciembre de 2026: parte del backend del equipo, integra las mejoras de la
versión preliminar de Marco y la página Nosotros restaurada por Kevin.

- Java 17 · Spring Boot 4.1.3 · Gradle (Groovy) · MySQL 8
- Grupo `com.autoflow`, artifact `javawokis`, paquete base `com.autoflow.javawokis`
- Login con sesión y cookie `JSESSIONID` (sin JWT, sin OAuth). **CSRF desactivado** por decisión del equipo.
- El front se sirve desde `src/main/resources/static` en el mismo origen (`http://localhost:8080`).
- **Todo se guarda en MySQL, incluido el carrito.** El front no usa `localStorage` ni `sessionStorage`.
- La compra es una **simulación**: los pedidos quedan con estado `SIMULADO` y no se cobra nada.

## Requisitos

- JDK 17 y MySQL 8.
- Internet la primera vez que se ejecute Gradle Wrapper (descarga Gradle 9.9.4).

## Cómo correrlo

1. Tener MySQL 8 encendido. La base `autoflow` se crea sola al arrancar.
2. Configurar las credenciales con variables de entorno. **Nunca escribas la contraseña real en
   `application.properties`**: ese archivo se sube a GitHub. Si no las defines, usa `root` / `root`.
   ```bash
   export DB_USER=root
   export DB_PASSWORD=tu_contraseña        # Windows (PowerShell): $env:DB_PASSWORD="tu_contraseña"
   ```
   También se pueden cambiar `DB_HOST`, `DB_PORT` y `DB_NAME`.
3. Arrancar:
   ```bash
   ./gradlew bootRun        # Windows: gradlew.bat bootRun
   ```
4. Abrir http://localhost:8080

Usuario administrador inicial: `admin@autoflow.mx` / `Admin123!` (cámbienlo antes de publicar).
`data.sql` lo inserta con `INSERT IGNORE`: no sobrescribe una cuenta que ya exista.

Cuenta de cliente para la demostración: `cliente.demo@autoflow.mx` / `Demo1234!`, con 3 pedidos de ejemplo (estado `SIMULADO`, total $5,038.23) para que el panel de administración tenga datos. Antes de un uso real, borren esos pedidos y desactiven la cuenta.

En IntelliJ hay que instalar el plugin de Lombok y activar *Annotation Processing*.

### Sesión y HTTPS

- La sesión vive en el servidor; la cookie `JSESSIONID` es `HttpOnly` y `SameSite=Lax`, y caduca tras 30 minutos sin uso.
- El logout (`POST /api/auth/logout`) invalida la sesión y borra la cookie.
- Si el administrador desactiva una cuenta, su sesión se cierra en la siguiente petición.
- Si la app se publica con HTTPS, definir `SESSION_COOKIE_SECURE=true`. En local (HTTP) se queda en `false`.

## Base de datos (9 tablas)

`usuario`, `producto`, `producto_caracteristica`, `cupon`, `pedido`, `detalle_pedido`,
`mensaje_contacto`, `carrito` y `detalle_carrito`.

- `src/main/resources/schema.sql`: crea las tablas con `CREATE TABLE IF NOT EXISTS` (no borra datos). Spring lo ejecuta al arrancar.
- `src/main/resources/data.sql`: catálogo (3 planes, 7 módulos), cupón AUTO10, admin y la cuenta de demostración con sus 3 pedidos. Solo inserta si faltan.
- `database/autoflow.sql`: instalación manual para Workbench (`mysql -u root -p < database/autoflow.sql`).
  Crea la base y las tablas que falten; **no** contiene `DROP DATABASE`. Haz respaldo antes de usarlo en una base con datos importantes.
- `database/migracion-estado-simulado.sql`: solo para una base creada con la versión anterior
  (ENUM `PAGADO`,`CANCELADO`); agrega el estado `SIMULADO`. Se ejecuta una vez.
- Hibernate está en `ddl-auto=validate`: revisa que las entidades coincidan con las tablas, pero no las cambia.
- Carritos: el de un cliente se liga a su `usuario_id`; el de un visitante, al `session_id` de su sesión.
  Al iniciar sesión, el carrito de visitante se suma al de la cuenta. Todos los días a las 3:00 a. m.
  se borran los carritos de visitante sin cambios en 30 días (`LimpiezaCarritosTask`).

## Capas (`com.autoflow.javawokis`)

| Paquete | Qué contiene |
|---|---|
| `controller` | Endpoints REST bajo `/api` |
| `security` | `SecurityConfig` (reglas por ruta), `UsuarioPrincipal`, `UsuarioDetailsService`, `UsuarioActivoFilter`, respuestas 401/403 en JSON |
| `dto` | Records de entrada (con validaciones) y salida; nunca se expone la entidad ni el hash |
| `service` | Reglas de negocio: carrito, checkout, IVA, cupones, productos, usuarios |
| `repository` | Interfaces Spring Data JPA |
| `model` | Entidades JPA y enums |
| `exception` | Excepciones propias y `GlobalExceptionHandler` |

## Endpoints

Acceso: **Público** sin sesión · **Cliente** con sesión · **Admin** con rol ADMIN.

| Método y ruta | Qué hace | Acceso |
|---|---|---|
| `POST /api/auth/registro` | Crea un CLIENTE (409 si el correo existe) | Público |
| `POST /api/auth/login` | Valida, crea la sesión, manda la cookie y junta el carrito de visitante | Público |
| `POST /api/auth/logout` | Cierra la sesión (204) | Cliente |
| `GET /api/auth/me` | Usuario de la sesión (401 si no hay) | Cliente |
| `GET /api/productos?tipo=PLAN\|MODULO` | Catálogo activo | Público |
| `GET /api/productos/{id}` | Un producto activo | Público |
| `GET /api/carrito` | Carrito actual (de la cuenta o del visitante) | Público |
| `POST /api/carrito/items` | Agrega `{productoId, cantidad}` (máximo 99 por producto) | Público |
| `PUT /api/carrito/items/{productoId}` | Cambia la cantidad `{cantidad}` | Público |
| `DELETE /api/carrito/items/{productoId}` | Quita un producto | Público |
| `DELETE /api/carrito` | Vacía el carrito | Público |
| `GET /api/cupones/{codigo}` | Porcentaje del cupón; 404 si no existe | Público |
| `POST /api/pedidos` | Checkout con el carrito guardado; 400 si está vacío | Cliente |
| `GET /api/pedidos/mios` | Historial del usuario | Cliente |
| `POST /api/contacto` | Guarda un mensaje | Público |
| `GET /api/admin/productos?buscar=&tipo=&activo=&page=0&size=10` | Lista paginada, incluye inactivos | Admin |
| `GET /api/admin/productos/{id}` | Un producto (activo o no) | Admin |
| `POST /api/admin/productos` · `PUT /api/admin/productos/{id}` | Crea o edita | Admin |
| `DELETE /api/admin/productos/{id}` | Borra; 409 si tiene ventas | Admin |
| `GET /api/admin/pedidos?page=0&size=20` | Todos los pedidos con detalle | Admin |
| `GET /api/admin/pedidos/resumen` | Número de pedidos e importe total (sin cancelados) | Admin |
| `GET /api/admin/mensajes?atendido=` | Mensajes de contacto | Admin |
| `PATCH /api/admin/mensajes/{id}/atendido?valor=true` | Marca atendido o pendiente | Admin |
| `GET /api/admin/usuarios?page=0&size=50` | Usuarios registrados | Admin |
| `PATCH /api/admin/usuarios/{id}/activo?valor=false` | Activa o desactiva una cuenta (no la propia ni el último admin) | Admin |

Cuerpo de `POST /api/pedidos`. Los productos y cantidades salen del carrito guardado en MySQL y los
precios de la tabla `producto`; el navegador no manda productos ni precios:

```json
{
  "facturacion": { "nombre": "María García", "email": "maria@ejemplo.com", "usoCfdi": "G03",
                   "calle": null, "ciudad": "Monterrey", "codigoPostal": "64000" },
  "metodoPago": "TARJETA",
  "codigoCupon": "AUTO10"
}
```

Totales: subtotal − descuento = base; IVA 16 % sobre la base; total = base + IVA (igual que `carrito.js`).
Los precios del catálogo son **antes de IVA**.

### Formato de error

```json
{ "timestamp": "...", "status": 400, "error": "Bad Request",
  "mensaje": "Hay campos con errores", "ruta": "/api/auth/registro",
  "errores": { "telefono": "El teléfono debe tener 10 dígitos" } }
```

Sin sesión en `/api/**` → 401; sin rol ADMIN → 403. Las páginas `/html/administracion-productos.html`
y `/html/mis-pedidos.html` redirigen al login si no hay sesión (y regresan solas después de entrar).

## Front conectado a la API

- `js/api.js`: cliente `AutoFlowApi` (fetch con la cookie de sesión, errores, `obtenerSesion()` con `GET /api/auth/me`). Se carga antes que los demás JS.
- `components.js`: carga header y footer, muestra Mi cuenta, Mis pedidos, Administración y Cerrar sesión según el rol, y el contador del carrito con `GET /api/carrito`.
- `registro.js` → `POST /api/auth/registro` · `login.js` → `POST /api/auth/login`.
- `products.js` → `GET /api/productos` y "Agregar al carrito" con `POST /api/carrito/items`.
- `carrito.js` → carrito con `/api/carrito`, cupón con `GET /api/cupones/{codigo}` y pedido con `POST /api/pedidos`. Si no hay sesión, manda al login y regresa al carrito.
- `mis-pedidos.js` → `GET /api/pedidos/mios`.
- `admin.js` → panel con pestañas: productos, pedidos (con resumen), mensajes y usuarios.
- `contacto.js` → `POST /api/contacto` · `nosotros.js` → animación de las tarjetas de misión y visión.
- Páginas informativas: `privacidad.html` y `terminos.html` (textos preliminares, no legales).
- Fotos del equipo en `assets/brand/team/`.
