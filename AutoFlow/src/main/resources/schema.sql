-- Esquema de Autoflow (7 tablas; el carrito vive en local stoage) Spring lo ejecuta al arrancar; usa IF NOT EXISTS
-- para no borrar datos. Para empezar desde cero, ejecuta database/autoflow.sql en Workbench.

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
    estado              ENUM('PAGADO','CANCELADO') NOT NULL DEFAULT 'PAGADO',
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