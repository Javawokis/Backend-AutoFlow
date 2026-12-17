-- Esquema de AutoFlow (7 tablas; el carrito vive en localStorage). Spring lo ejecuta al arrancar; usa IF NOT EXISTS
-- para no borrar datos. Para empezar desde cero, ejecuta database/autoflow.sql en Workbench.

<<<<<<< HEAD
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

=======
>>>>>>> develop
