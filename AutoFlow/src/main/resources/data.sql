-- Datos iniciales de AutoFlow. Spring ejecuta este archivo en cada arranque,
-- así que cada bloque solo inserta si la tabla está vacía (o el registro no existe).
-- Así, si el admin borra un producto, no vuelve a aparecer al reiniciar.

<<<<<<< HEAD
-- Usuario administrador inicial: admin@autoflow.mx / Admin123!  (CAMBIAR la contraseña)
INSERT IGNORE INTO usuario (nombre_completo, telefono, email, password_hash, rol, activo) VALUES
('Administrador AutoFlow', '5500000000', 'admin@autoflow.mx', '$2a$10$FQyegqxF97obEhj7zAqO9u4PxNDxedRNIfgQUYJizHra./d6g8eKm', 'ADMIN', TRUE);

=======
>>>>>>> develop
