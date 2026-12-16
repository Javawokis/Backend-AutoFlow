-- Datos iniciales de AutoFlow. Spring ejecuta este archivo en cada arranque,
-- así que cada bloque solo inserta si la tabla está vacía (o el registro no existe).
-- Así, si el admin borra un producto, no vuelve a aparecer al reiniciar.

-- Usuario administrador inicial: admin@autoflow.mx / Admin123!  (CAMBIAR la contraseña)
INSERT IGNORE INTO usuario (nombre_completo, telefono, email, password_hash, rol, activo) VALUES
('Administrador AutoFlow', '5500000000', 'admin@autoflow.mx', '$2a$10$FQyegqxF97obEhj7zAqO9u4PxNDxedRNIfgQUYJizHra./d6g8eKm', 'ADMIN', TRUE);

-- Cupón AUTO10 al 10% (D4)
INSERT IGNORE INTO cupon (codigo, porcentaje, activo) VALUES ('AUTO10', 10.00, TRUE);

-- Catálogo: 3 planes y 7 módulos de frontend/data/catalogo.json. Precios sin IVA (D2).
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

