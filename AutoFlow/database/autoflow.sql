-- AutoFlow: instalación/actualización segura para MySQL 8.
-- No elimina la base de datos ni los datos existentes.
CREATE DATABASE IF NOT EXISTS autoflow CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE autoflow;

-- Esquema de AutoFlow. Se ejecuta al arrancar y no elimina datos existentes.

CREATE TABLE IF NOT EXISTS usuario (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo  VARCHAR(120) NOT NULL,
    telefono         VARCHAR(15)  NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    password_hash    VARCHAR(255) NOT NULL,
    rol              ENUM('CLIENTE','ADMIN') NOT NULL DEFAULT 'CLIENTE',
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_registro   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS producto (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(70)   NOT NULL UNIQUE,
    descripcion     VARCHAR(180)  NOT NULL,
    tipo            ENUM('PLAN','MODULO') NOT NULL,
    precio          DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    icono           VARCHAR(50),
    etiqueta        VARCHAR(40),
    destacado       BOOLEAN  NOT NULL DEFAULT FALSE,
    activo          BOOLEAN  NOT NULL DEFAULT TRUE,
    fecha_creacion  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS producto_caracteristica (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    producto_id  BIGINT       NOT NULL,
    texto        VARCHAR(150) NOT NULL,
    orden        TINYINT      NOT NULL DEFAULT 0,
    FOREIGN KEY (producto_id) REFERENCES producto(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS cupon (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo      VARCHAR(20)  NOT NULL UNIQUE,
    porcentaje  DECIMAL(5,2) NOT NULL CHECK (porcentaje > 0 AND porcentaje <= 100),
    activo      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS pedido (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id          BIGINT        NOT NULL,
    facturacion_nombre  VARCHAR(120)  NOT NULL,
    facturacion_email   VARCHAR(150)  NOT NULL,
    uso_cfdi            VARCHAR(5)    NOT NULL,
    calle               VARCHAR(150),
    ciudad              VARCHAR(80)   NOT NULL,
    codigo_postal       CHAR(5)       NOT NULL,
    metodo_pago         ENUM('TARJETA','PAYPAL','TRANSFERENCIA') NOT NULL,
    codigo_cupon        VARCHAR(20),
    subtotal            DECIMAL(10,2) NOT NULL,
    descuento           DECIMAL(10,2) NOT NULL DEFAULT 0,
    iva                 DECIMAL(10,2) NOT NULL,
    total               DECIMAL(10,2) NOT NULL,
    estado              ENUM('SIMULADO','PAGADO','CANCELADO') NOT NULL DEFAULT 'SIMULADO',
    fecha               DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id        BIGINT        NOT NULL,
    producto_id      BIGINT        NOT NULL,
    cantidad         INT           NOT NULL DEFAULT 1 CHECK (cantidad > 0),
    precio_unitario  DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (pedido_id)   REFERENCES pedido(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES producto(id),
    UNIQUE (pedido_id, producto_id)
);

CREATE TABLE IF NOT EXISTS mensaje_contacto (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre           VARCHAR(120)  NOT NULL,
    email            VARCHAR(150)  NOT NULL,
    nombre_comercio  VARCHAR(120),
    motivo           ENUM('PLANES','SOPORTE','VENTAS','OTRO') NOT NULL,
    mensaje          VARCHAR(1000) NOT NULL,
    atendido         BOOLEAN       NOT NULL DEFAULT FALSE,
    fecha            DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Carritos persistidos: usuario_id para clientes autenticados o session_id para visitantes.
CREATE TABLE IF NOT EXISTS carrito (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id          BIGINT NULL UNIQUE,
    session_id          VARCHAR(100) NULL UNIQUE,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- Sin CHECK de "un solo dueño": MySQL no permite un CHECK sobre una columna con ON DELETE CASCADE
    -- (error 3823). La regla la cumple CarritoService.
    CONSTRAINT fk_carrito_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS detalle_carrito (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    carrito_id  BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad    INT NOT NULL DEFAULT 1 CHECK (cantidad BETWEEN 1 AND 99),
    CONSTRAINT uq_detalle_carrito UNIQUE (carrito_id, producto_id),
    CONSTRAINT fk_detalle_carrito_carrito FOREIGN KEY (carrito_id) REFERENCES carrito(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_carrito_producto FOREIGN KEY (producto_id) REFERENCES producto(id) ON DELETE CASCADE
);

-- Datos iniciales de AutoFlow. Spring ejecuta este archivo en cada arranque,
-- así que cada bloque solo inserta si la tabla está vacía (o el registro no existe).
-- Así, si el admin borra un producto, no vuelve a aparecer al reiniciar.

-- Usuario administrador inicial: admin@autoflow.mx / Admin123!  (CAMBIAR la contraseña)
INSERT IGNORE INTO usuario (nombre_completo, telefono, email, password_hash, rol, activo) VALUES
('Administrador AutoFlow', '5500000000', 'admin@autoflow.mx', '$2a$10$FQyegqxF97obEhj7zAqO9u4PxNDxedRNIfgQUYJizHra./d6g8eKm', 'ADMIN', TRUE);

-- Cupón AUTO10 al 10% (D4)
INSERT IGNORE INTO cupon (codigo, porcentaje, activo) VALUES ('AUTO10', 10.00, TRUE);

-- Catálogo inicial: 3 planes y 7 módulos. MySQL es la fuente oficial de los productos. Precios sin IVA.
INSERT INTO producto (id, nombre, descripcion, tipo, precio, icono, etiqueta, destacado, activo)
SELECT t.* FROM (
    SELECT 1 AS id, 'Plan Esencial' AS nombre, 'El primer paso para vender sin estar siempre en línea.' AS descripcion, 'PLAN' AS tipo, 499.00 AS precio, 'bi-flower1' AS icono, 'Plan mensual' AS etiqueta, FALSE AS destacado, TRUE AS activo
    UNION ALL
    SELECT 2, 'Plan Crecimiento', 'Para negocios que buscan escalar sus ventas automáticas.', 'PLAN', 999.00, 'bi-rocket', 'Más popular', TRUE, TRUE
    UNION ALL
    SELECT 3, 'Plan Pro', 'Potencia total y soporte prioritario para empresas consolidadas.', 'PLAN', 1799.00, 'bi-gem', 'Plan avanzado', FALSE, TRUE
    UNION ALL
    SELECT 4, 'Cotizador', 'Calcula presupuestos y cotizaciones automáticas en el chat.', 'MODULO', 249.00, 'bi-calculator', 'Módulo adicional', FALSE, TRUE
    UNION ALL
    SELECT 5, 'Catálogo', 'Muestra tus productos y servicios de forma interactiva.', 'MODULO', 199.00, 'bi-journal-text', 'Módulo adicional', FALSE, TRUE
    UNION ALL
    SELECT 6, 'Envíos', 'Gestiona tarifas y zonas de cobertura de entrega fácilmente.', 'MODULO', 299.00, 'bi-truck', 'Módulo adicional', FALSE, TRUE
    UNION ALL
    SELECT 7, 'Hosting o Espacio en Nube', 'Infraestructura robusta y segura para tus aplicaciones y datos.', 'MODULO', 299.00, 'bi-cloud-arrow-up', 'Módulo adicional', FALSE, TRUE
    UNION ALL
    SELECT 8, 'Mantenimiento', 'Soporte técnico continuo y actualizaciones preventivas.', 'MODULO', 499.00, 'bi-tools', 'Módulo adicional', FALSE, TRUE
    UNION ALL
    SELECT 9, 'Dominio', 'Protege y personaliza la identidad digital de tu marca.', 'MODULO', 249.00, 'bi-globe', 'Módulo adicional', FALSE, TRUE
    UNION ALL
    SELECT 10, 'Pasarela de Pagos', 'Recibe pagos con tarjetas de crédito, débito y transferencias.', 'MODULO', 399.00, 'bi-credit-card', 'Módulo adicional', FALSE, TRUE
) t
WHERE NOT EXISTS (SELECT 1 FROM producto);

INSERT INTO producto_caracteristica (producto_id, texto, orden)
SELECT t.producto_id, t.texto, t.orden FROM (
    SELECT 1 AS producto_id, '1 número de WhatsApp' AS texto, 0 AS orden
    UNION ALL
    SELECT 1, 'Catálogo de hasta 50 productos', 1
    UNION ALL
    SELECT 1, 'Respuestas automáticas básicas', 2
    UNION ALL
    SELECT 2, '3 números de WhatsApp', 0
    UNION ALL
    SELECT 2, 'Catálogo ilimitado de productos', 1
    UNION ALL
    SELECT 2, 'Automatizaciones avanzadas e IA', 2
    UNION ALL
    SELECT 3, 'Números de WhatsApp ilimitados', 0
    UNION ALL
    SELECT 3, 'Multi-agente para atención al cliente', 1
    UNION ALL
    SELECT 3, 'Integraciones y webhooks personalizados', 2
    UNION ALL
    SELECT 4, 'Generación de cotizaciones en PDF', 0
    UNION ALL
    SELECT 4, 'Cálculo de precios por medidas o piezas', 1
    UNION ALL
    SELECT 4, 'Envío directo al cliente por WhatsApp', 2
    UNION ALL
    SELECT 5, 'Galería visual optimizada', 0
    UNION ALL
    SELECT 5, 'Categorías y buscador integrado', 1
    UNION ALL
    SELECT 5, 'Sincronización de stock en tiempo real', 2
    UNION ALL
    SELECT 6, 'Cálculo automático de costo por zona', 0
    UNION ALL
    SELECT 6, 'Integración con guías de envío', 1
    UNION ALL
    SELECT 6, 'Notificaciones de estado de entrega', 2
    UNION ALL
    SELECT 7, '99.9% de uptime garantizado', 0
    UNION ALL
    SELECT 7, 'Respaldos (backups) automáticos', 1
    UNION ALL
    SELECT 7, 'Certificado SSL incluido', 2
    UNION ALL
    SELECT 8, 'Monitoreo constante de sistemas', 0
    UNION ALL
    SELECT 8, 'Actualizaciones de seguridad', 1
    UNION ALL
    SELECT 8, 'Bolsa de horas para ajustes menores', 2
    UNION ALL
    SELECT 9, 'Registro de dominio (.com o .mx)', 0
    UNION ALL
    SELECT 9, 'Gestión de DNS simplificada', 1
    UNION ALL
    SELECT 9, 'Renovación automática opcional', 2
    UNION ALL
    SELECT 10, 'Cobros seguros en línea', 0
    UNION ALL
    SELECT 10, 'Compatibilidad con principales pasarelas', 1
    UNION ALL
    SELECT 10, 'Reportes de transacciones detallados', 2
) t
JOIN producto p ON p.id = t.producto_id
WHERE NOT EXISTS (SELECT 1 FROM producto_caracteristica);

-- ============================================================================
-- DATOS DE DEMOSTRACIÓN para la presentación (Backend 5).
-- Cuenta de cliente de prueba: cliente.demo@autoflow.mx / Demo1234!
-- Tiene 3 pedidos de ejemplo (estado SIMULADO) para que el panel de
-- administración no se vea vacío. Solo se insertan si esa cuenta no tiene pedidos.
-- Para quitarlos antes de un uso real: borrar sus pedidos y desactivar la cuenta.
-- ============================================================================
INSERT IGNORE INTO usuario (nombre_completo, telefono, email, password_hash, rol, activo) VALUES
('Cliente Demo', '5512345678', 'cliente.demo@autoflow.mx', '$2a$10$dABCcNVGNGivg91YgxVG.ukQ7OQWUnsVkLo7Ten8cUlMlWfdLq9he', 'CLIENTE', TRUE);

-- Pedidos: totales calculados igual que PedidoService (descuento, luego IVA 16 %).
--   1) Plan Crecimiento + 2 Cotizador con AUTO10: 1497.00 - 149.70 + 215.57 = 1562.87
--   2) Plan Esencial sin cupón:                    499.00 + 79.84          = 578.84
--   3) Plan Pro + Envíos + Pasarela de Pagos:      2497.00 + 399.52        = 2896.52
INSERT INTO pedido (usuario_id, facturacion_nombre, facturacion_email, uso_cfdi, calle, ciudad, codigo_postal,
                    metodo_pago, codigo_cupon, subtotal, descuento, iva, total, estado, fecha)
SELECT u.id, 'Cliente Demo', 'cliente.demo@autoflow.mx', 'G03', NULL, t.ciudad, t.cp,
       t.metodo, t.cupon, t.subtotal, t.descuento, t.iva, t.total, 'SIMULADO', t.fecha
FROM usuario u
JOIN (
    SELECT 'Ciudad de México' AS ciudad, '06600' AS cp, 'TARJETA' AS metodo, 'AUTO10' AS cupon,
           1497.00 AS subtotal, 149.70 AS descuento, 215.57 AS iva, 1562.87 AS total, '2026-12-10 10:15:00' AS fecha
    UNION ALL
    SELECT 'Puebla', '72000', 'TRANSFERENCIA', NULL, 499.00, 0.00, 79.84, 578.84, '2026-12-12 16:40:00'
    UNION ALL
    SELECT 'Guadalajara', '44100', 'PAYPAL', NULL, 2497.00, 0.00, 399.52, 2896.52, '2026-12-15 12:05:00'
) t
WHERE u.email = 'cliente.demo@autoflow.mx'
  AND NOT EXISTS (SELECT 1 FROM pedido x WHERE x.usuario_id = u.id);

-- Detalle de esos pedidos (se identifican por la fecha); precio_unitario = precio del catálogo inicial.
INSERT INTO detalle_pedido (pedido_id, producto_id, cantidad, precio_unitario)
SELECT p.id, t.producto_id, t.cantidad, t.precio
FROM pedido p
JOIN usuario u ON u.id = p.usuario_id AND u.email = 'cliente.demo@autoflow.mx'
JOIN (
    SELECT '2026-12-10 10:15:00' AS fecha, 2 AS producto_id, 1 AS cantidad, 999.00 AS precio
    UNION ALL SELECT '2026-12-10 10:15:00', 4, 2, 249.00
    UNION ALL SELECT '2026-12-12 16:40:00', 1, 1, 499.00
    UNION ALL SELECT '2026-12-15 12:05:00', 3, 1, 1799.00
    UNION ALL SELECT '2026-12-15 12:05:00', 6, 1, 299.00
    UNION ALL SELECT '2026-12-15 12:05:00', 10, 1, 399.00
) t ON p.fecha = t.fecha
JOIN producto pr ON pr.id = t.producto_id
WHERE NOT EXISTS (SELECT 1 FROM detalle_pedido d WHERE d.pedido_id = p.id);
