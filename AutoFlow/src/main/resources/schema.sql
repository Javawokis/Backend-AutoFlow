-- Esquema de AutoFlow (7 tablas; el carrito vive en localStorage). Spring lo ejecuta al arrancar; usa IF NOT EXISTS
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

