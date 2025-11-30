-- ============================================================================
-- Script SQL para Insertar Datos Iniciales: soporti_db
-- Sistema de Gestión de Tickets de Soporte Técnico
-- Fecha: 28 de octubre de 2025
-- NOTA: Datos actualizados con fechas tipo DATE (YYYY-MM-DD)
-- ============================================================================

USE soporti_db;

-- ============================================================================
-- INSERTAR USUARIOS (5 usuarios con diferentes roles)
-- Contraseñas: todas son "password123" encriptadas con BCrypt
-- Hash BCrypt: $2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6
-- ============================================================================

INSERT INTO usuarios (username, password, email, rol, activo, cuentaBloqueada, intentosFallidos, nombreCompleto, avatar, fechaCreacion)
VALUES
    ('admin', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'admin@soporti.com', 'ADMIN', TRUE, FALSE, 0, 'Administrador del Sistema', NULL, '2025-01-01 08:00:00'),
    ('luis.tech', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'luis.martinez@soporti.com', 'TECNICO', TRUE, FALSE, 0, 'Luis Martínez', NULL, '2025-01-05 09:00:00'),
    ('maria.tech', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'maria.garcia@soporti.com', 'TECNICO', TRUE, FALSE, 0, 'María García', NULL, '2025-01-05 09:00:00'),
    ('diego.tech', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'diego.lopez@soporti.com', 'TECNICO', TRUE, FALSE, 0, 'Diego López', NULL, '2025-01-05 09:00:00'),
    ('claudia.tech', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'claudia.ruiz@soporti.com', 'TECNICO', TRUE, FALSE, 0, 'Claudia Ruiz', NULL, '2025-01-05 09:00:00'),
    -- Usuarios CLIENTES (rol USER) para testing
    ('juan.cliente', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'juan.perez@email.com', 'USER', TRUE, FALSE, 0, 'Juan Pérez', NULL, '2025-01-10 10:00:00'),
    ('ana.cliente', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'ana.torres@email.com', 'USER', TRUE, FALSE, 0, 'Ana Torres', NULL, '2025-01-10 10:00:00'),
    ('ricardo.cliente', '$2a$10$ZykhfM.K99lo/7dGG.leMOTzkfESxAGixehypuLyCoOCayKQNOHS6', 'ricardo.lima@email.com', 'USER', TRUE, FALSE, 0, 'Ricardo Lima', NULL, '2025-01-10 10:00:00');

-- ============================================================================
-- INSERTAR TÉCNICOS (4 técnicos asociados a usuarios)
-- ============================================================================

INSERT INTO tecnicos (codigo, nombre, email, telefono, especialidad, usuario_id, nivel, activo, ticketsAsignados, ticketsResueltos, promedioResolucion, fechaRegistro)
VALUES
    ('TEC-001', 'Luis Martínez', 'luis.martinez@soporti.com', '+51987654321', 'Hardware', 
     (SELECT id FROM usuarios WHERE username = 'luis.tech'), 'SENIOR', TRUE, 3, 15, 2.8, '2025-01-05 09:30:00'),
    
    ('TEC-002', 'María García', 'maria.garcia@soporti.com', '+51987654322', 'Software', 
     (SELECT id FROM usuarios WHERE username = 'maria.tech'), 'SEMI_SENIOR', TRUE, 2, 12, 3.2, '2025-01-05 09:30:00'),
    
    ('TEC-003', 'Diego López', 'diego.lopez@soporti.com', '+51987654323', 'Redes', 
     (SELECT id FROM usuarios WHERE username = 'diego.tech'), 'SENIOR', TRUE, 2, 18, 2.1, '2025-01-05 09:30:00'),
    
    ('TEC-004', 'Claudia Ruiz', 'claudia.ruiz@soporti.com', '+51987654324', 'Software', 
     (SELECT id FROM usuarios WHERE username = 'claudia.tech'), 'JUNIOR', TRUE, 2, 8, 3.5, '2025-01-05 09:30:00');

-- ============================================================================
-- INSERTAR TICKETS (12 tickets iniciales)
-- Nota: IDs con formato TK-00001, TK-00002, etc.
-- Nota: Incluye tanto tecnico_id (FK) como tecnicoAsignado (campo legacy para compatibilidad)
-- Nota: cliente_usuario_id vincula tickets con usuarios clientes para tracking
-- ============================================================================

INSERT INTO tickets (id, cliente, equipo, descripcion, estado, tecnico_id, tecnicoAsignado, cliente_usuario_id, prioridad, categoria, bloqueado, motivoBloqueo, slaHoras, fechaInicio, fechaLimite, fechaFin, duracionHoras, fechaCreacion, fechaActualizacion)
VALUES
    -- Tickets asignados a Luis (TEC-001) - Juan Pérez es cliente registrado
    ('TK-00001', 'Juan Pérez', 'Laptop Dell', 'No enciende', 'Asignado', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-001'), 'Luis Martínez', 
     (SELECT id FROM usuarios WHERE username = 'juan.cliente'),
     'Alta', 'Hardware', FALSE, NULL, 72, '2025-10-28', '2025-11-03', NULL, 0.0, '2025-10-28 09:00:00', '2025-10-28 09:00:00'),
    
    ('TK-00007', 'María Cieza', 'All-in-One HP', 'Pantalla parpadea', 'Asignado', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-001'), 'Luis Martínez', 
     NULL,
     'Media', 'Hardware', FALSE, NULL, 72, '2025-10-29', '2025-11-04', NULL, 0.0, '2025-10-29 09:00:00', '2025-10-29 09:00:00'),
    
    ('TK-00012', 'Tienda ABC', 'POS Verifone', 'No procesa pagos', 'Listo para entrega', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-001'), 'Luis Martínez', 
     NULL,
     'Alta', 'Software', FALSE, NULL, 48, '2025-10-28', '2025-11-02', NULL, 0.0, '2025-10-28 09:00:00', '2025-10-29 15:00:00'),
    
    -- Tickets asignados a María (TEC-002) - Ricardo Lima es cliente registrado
    ('TK-00003', 'Ricardo Lima', 'PC Lenovo', 'Lento al iniciar', 'Listo para entrega', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-002'), 'María García', 
     (SELECT id FROM usuarios WHERE username = 'ricardo.cliente'),
     'Media', 'Software', FALSE, NULL, 72, '2025-10-28', '2025-11-03', NULL, 0.0, '2025-10-28 09:00:00', '2025-10-29 14:00:00'),
    
    ('TK-00010', 'Pedro Ramos', 'Impresora Epson', 'Tinta baja', 'Entregado', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-002'), 'María García', 
     NULL,
     'Baja', 'Periféricos', FALSE, NULL, 24, '2025-10-27', '2025-11-01', '2025-10-28', 2.4, '2025-10-27 09:00:00', '2025-10-28 13:00:00'),
    
    -- Tickets asignados a Diego (TEC-003)
    ('TK-00004', 'Empresa ACME', 'Servidor', 'Actualización pendiente', 'Asignado', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-003'), 'Diego López', 
     NULL,
     'Alta', 'Software', FALSE, NULL, 96, '2025-10-30', '2025-11-10', NULL, 0.0, '2025-10-30 09:00:00', '2025-10-30 09:00:00'),
    
    ('TK-00008', 'Servicios XYZ', 'Router Cisco', 'Intermitencia de red', 'Listo para entrega', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-003'), 'Diego López', 
     NULL,
     'Crítica', 'Redes', FALSE, NULL, 24, '2025-10-29', '2025-11-02', NULL, 0.0, '2025-10-29 09:00:00', '2025-10-29 12:00:00'),
    
    -- Tickets asignados a Claudia (TEC-004)
    ('TK-00005', 'Laura Gómez', 'MacBook Pro', 'Batería no carga', 'Entregado', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-004'), 'Claudia Ruiz', 
     NULL,
     'Alta', 'Hardware', FALSE, NULL, 72, '2025-10-26', '2025-11-01', '2025-10-29', 3.0, '2025-10-26 09:00:00', '2025-10-29 16:00:00'),
    
    ('TK-00011', 'SoftPlus', 'Servidor Linux', 'Disco casi lleno', 'Asignado', 
     (SELECT id FROM tecnicos WHERE codigo = 'TEC-004'), 'Claudia Ruiz', 
     NULL,
     'Crítica', 'Software', TRUE, 'Esperando ventana de mantenimiento', 120, '2025-10-30', '2025-11-15', NULL, 0.0, '2025-10-30 09:00:00', '2025-10-30 09:00:00'),
    
    -- Tickets sin asignar (en Backlog) - Ana Torres es cliente registrada
    ('TK-00002', 'Ana Torres', 'Impresora HP', 'Atasco de papel', 'Backlog', 
     NULL, '', 
     (SELECT id FROM usuarios WHERE username = 'ana.cliente'),
     'Media', 'Periféricos', FALSE, NULL, 48, '2025-10-30', '2025-11-05', NULL, 0.0, '2025-10-30 09:00:00', '2025-10-30 09:00:00'),
    
    ('TK-00006', 'Gonzalo Ruiz', 'PC ASUS', 'Ruido en ventilador', 'Backlog', 
     NULL, '', 
     NULL,
     'Baja', 'Hardware', FALSE, NULL, 120, '2025-10-30', '2025-11-10', NULL, 0.0, '2025-10-30 09:00:00', '2025-10-30 09:00:00'),
    
    ('TK-00009', 'Carmen Vidal', 'Laptop Acer', 'Teclado no responde', 'Backlog', 
     NULL, '', 
     NULL,
     'Media', 'Hardware', FALSE, NULL, 72, '2025-10-30', '2025-11-05', NULL, 0.0, '2025-10-30 09:00:00', '2025-10-30 09:00:00');


-- ============================================================================
-- INSERTAR ETIQUETAS DE TICKETS
-- ============================================================================

INSERT INTO ticket_etiquetas (ticket_idNumerico, etiquetas)
SELECT idNumerico, 'arranque' FROM tickets WHERE id = 'TK-00001'
UNION ALL
SELECT idNumerico, 'fuente' FROM tickets WHERE id = 'TK-00001'
UNION ALL
SELECT idNumerico, 'impresora' FROM tickets WHERE id = 'TK-00002'
UNION ALL
SELECT idNumerico, 'rendimiento' FROM tickets WHERE id = 'TK-00003'
UNION ALL
SELECT idNumerico, 'parcheo' FROM tickets WHERE id = 'TK-00004'
UNION ALL
SELECT idNumerico, 'batería' FROM tickets WHERE id = 'TK-00005'
UNION ALL
SELECT idNumerico, 'ventilación' FROM tickets WHERE id = 'TK-00006'
UNION ALL
SELECT idNumerico, 'pantalla' FROM tickets WHERE id = 'TK-00007'
UNION ALL
SELECT idNumerico, 'router' FROM tickets WHERE id = 'TK-00008'
UNION ALL
SELECT idNumerico, 'latencia' FROM tickets WHERE id = 'TK-00008'
UNION ALL
SELECT idNumerico, 'teclado' FROM tickets WHERE id = 'TK-00009'
UNION ALL
SELECT idNumerico, 'mantenimiento' FROM tickets WHERE id = 'TK-00010'
UNION ALL
SELECT idNumerico, 'almacenamiento' FROM tickets WHERE id = 'TK-00011'
UNION ALL
SELECT idNumerico, 'pos' FROM tickets WHERE id = 'TK-00012'
UNION ALL
SELECT idNumerico, 'pagos' FROM tickets WHERE id = 'TK-00012';


-- ============================================================================
-- INSERTAR TRANSICIONES DE ESTADO
-- ============================================================================

-- Transiciones para TK-2001 (Backlog -> Asignado por Luis)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-28 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'luis.tech'),
    'Luis Martínez', 
    'Ticket asignado a técnico'
FROM tickets WHERE id = 'TK-00001';

-- Transiciones para TK-2003 (Backlog -> Asignado -> Listo para entrega por María)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-28 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'maria.tech'),
    'María García', 
    'Ticket asignado'
FROM tickets WHERE id = 'TK-00003'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-29 14:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'maria.tech'),
    'María García', 
    'Reparación completada'
FROM tickets WHERE id = 'TK-00003';

-- Transiciones para TK-2004 (Backlog -> Asignado por Diego)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-30 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'diego.tech'),
    'Diego López', 
    'Ticket asignado'
FROM tickets WHERE id = 'TK-00004';

-- Transiciones para TK-2005 (Backlog -> Asignado -> Listo para entrega -> Entregado por Claudia)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-26 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'claudia.tech'),
    'Claudia Ruiz', 
    'Ticket asignado'
FROM tickets WHERE id = 'TK-00005'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-28 16:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'claudia.tech'),
    'Claudia Ruiz', 
    'Reparación completada'
FROM tickets WHERE id = 'TK-00005'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-29 16:00:00', 
    'Listo para entrega', 
    'Entregado',
    (SELECT id FROM usuarios WHERE username = 'claudia.tech'),
    'Claudia Ruiz', 
    'Entregado al cliente'
FROM tickets WHERE id = 'TK-00005';

-- Transiciones para TK-2007 (Backlog -> Asignado por Luis)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-29 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'luis.tech'),
    'Luis Martínez', 
    'Ticket asignado'
FROM tickets WHERE id = 'TK-00007';

-- Transiciones para TK-2008 (Backlog -> Asignado -> Listo para entrega por Diego)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-29 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'diego.tech'),
    'Diego López', 
    'Ticket asignado - Prioridad crítica'
FROM tickets WHERE id = 'TK-00008'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-29 12:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'diego.tech'),
    'Diego López', 
    'Problema de red resuelto'
FROM tickets WHERE id = 'TK-00008';

-- Transiciones para TK-2010 (Backlog -> Asignado -> Listo para entrega -> Entregado por María)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-27 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'maria.tech'),
    'María García', 
    'Ticket asignado'
FROM tickets WHERE id = 'TK-00010'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-28 11:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'maria.tech'),
    'María García', 
    'Cartucho reemplazado'
FROM tickets WHERE id = 'TK-00010'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-28 13:00:00', 
    'Listo para entrega', 
    'Entregado',
    (SELECT id FROM usuarios WHERE username = 'maria.tech'),
    'María García', 
    'Entregado al cliente'
FROM tickets WHERE id = 'TK-00010';

-- Transiciones para TK-2011 (Backlog -> Asignado por Claudia)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-30 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'claudia.tech'),
    'Claudia Ruiz', 
    'Ticket asignado - Crítico'
FROM tickets WHERE id = 'TK-00011';

-- Transiciones para TK-2012 (Backlog -> Asignado -> Listo para entrega por Luis)
INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario_id, usuario, comentario)
SELECT 
    idNumerico, 
    '2025-10-28 10:00:00', 
    'Backlog', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'luis.tech'),
    'Luis Martínez', 
    'Ticket asignado'
FROM tickets WHERE id = 'TK-00012'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-29 15:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'luis.tech'),
    'Luis Martínez', 
    'Sistema POS configurado correctamente'
FROM tickets WHERE id = 'TK-00012';


-- ============================================================================
-- INSERTAR HISTORIAL DE TICKETS
-- ============================================================================

-- Historial para TK-2003 (por María)
INSERT INTO historial_ticket (ticket_id, marcaTiempo, fechaHora, estadoAnterior, estadoNuevo, usuario_id, usuario, nota)
SELECT 
    idNumerico, 
    '2025-10-28 10:00:00', 
    '2025-10-28 10:00:00', 
    '', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'maria.tech'),
    'María García', 
    'Ticket creado y asignado'
FROM tickets WHERE id = 'TK-00003'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-29 14:00:00', 
    '2025-10-29 14:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'maria.tech'),
    'María García', 
    'Se limpió el disco y optimizó el sistema'
FROM tickets WHERE id = 'TK-00003';

-- Historial para TK-2005 (por Claudia)
INSERT INTO historial_ticket (ticket_id, marcaTiempo, fechaHora, estadoAnterior, estadoNuevo, usuario_id, usuario, nota)
SELECT 
    idNumerico, 
    '2025-10-26 10:00:00', 
    '2025-10-26 10:00:00', 
    '', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'claudia.tech'),
    'Claudia Ruiz', 
    'Ticket creado y asignado'
FROM tickets WHERE id = 'TK-00005'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-28 16:00:00', 
    '2025-10-28 16:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'claudia.tech'),
    'Claudia Ruiz', 
    'Batería reemplazada y probada'
FROM tickets WHERE id = 'TK-00005'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-29 16:00:00', 
    '2025-10-29 16:00:00', 
    'Listo para entrega', 
    'Entregado',
    (SELECT id FROM usuarios WHERE username = 'claudia.tech'),
    'Claudia Ruiz', 
    'Cliente recogió el equipo'
FROM tickets WHERE id = 'TK-00005';

-- Historial para TK-2008 (por Diego)
INSERT INTO historial_ticket (ticket_id, marcaTiempo, fechaHora, estadoAnterior, estadoNuevo, usuario_id, usuario, nota)
SELECT 
    idNumerico, 
    '2025-10-29 10:00:00', 
    '2025-10-29 10:00:00', 
    '', 
    'Asignado',
    (SELECT id FROM usuarios WHERE username = 'diego.tech'),
    'Diego López', 
    'Problema crítico de red - atención inmediata'
FROM tickets WHERE id = 'TK-00008'
UNION ALL
SELECT 
    idNumerico, 
    '2025-10-29 12:00:00', 
    '2025-10-29 12:00:00', 
    'Asignado', 
    'Listo para entrega',
    (SELECT id FROM usuarios WHERE username = 'diego.tech'),
    'Diego López', 
    'Router reconfigurado, problema resuelto'
FROM tickets WHERE id = 'TK-00008';


-- ============================================================================
-- INSERTAR REPUESTOS (10 repuestos iniciales)
-- ============================================================================

INSERT INTO repuestos (codigo, nombre, categoria, cantidadDisponible, stockMinimo, ubicacion, precioUnitario, fechaCreacion, fechaActualizacion)
VALUES
    ('REP-001', 'Disco SSD 500GB', 'Almacenamiento', 12, 3, 'Almacén A', 85.50, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-002', 'Memoria RAM 8GB', 'Memoria', 3, 3, 'Almacén B', 45.00, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-003', 'Tóner HP 12A', 'Consumible', 1, 3, 'Almacén B', 35.00, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-004', 'Ventilador CPU', 'Refrigeración', 7, 2, 'Almacén C', 12.50, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-005', 'Cable HDMI 2m', 'Cables', 2, 3, 'Almacén A', 8.00, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-006', 'Fuente 500W', 'Energía', 5, 2, 'Almacén C', 42.00, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-007', 'Mouse USB', 'Periférico', 14, 5, 'Almacén A', 6.50, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-008', 'Teclado USB', 'Periférico', 9, 4, 'Almacén A', 15.00, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-009', 'Router WiFi', 'Redes', 4, 2, 'Almacén D', 55.00, '2025-01-15 10:00:00', '2025-01-15 10:00:00'),
    ('REP-010', 'Pantalla 24"', 'Monitor', 2, 3, 'Almacén D', 180.00, '2025-01-15 10:00:00', '2025-01-15 10:00:00');


-- ============================================================================
-- VERIFICAR DATOS INSERTADOS
-- ============================================================================

SELECT 
    'Datos iniciales insertados correctamente' AS mensaje,
    (SELECT COUNT(*) FROM usuarios) AS total_usuarios,
    (SELECT COUNT(*) FROM tecnicos) AS total_tecnicos,
    (SELECT COUNT(*) FROM tickets) AS total_tickets,
    (SELECT COUNT(*) FROM ticket_etiquetas) AS total_etiquetas,
    (SELECT COUNT(*) FROM transicion_estado) AS total_transiciones,
    (SELECT COUNT(*) FROM historial_ticket) AS total_historial,
    (SELECT COUNT(*) FROM repuestos) AS total_repuestos;

-- Mostrar usuarios y sus técnicos asociados
SELECT 
    u.username,
    u.nombreCompleto,
    u.rol,
    t.codigo AS tecnico_codigo,
    t.nombre AS tecnico_nombre,
    t.especialidad,
    t.nivel
FROM usuarios u
LEFT JOIN tecnicos t ON t.usuario_id = u.id
ORDER BY u.id;

-- Mostrar resumen de tickets por estado
SELECT 
    estado, 
    COUNT(*) AS cantidad 
FROM tickets 
GROUP BY estado 
ORDER BY cantidad DESC;

-- Mostrar tickets asignados por técnico
SELECT 
    t.codigo AS tecnico_codigo,
    t.nombre AS tecnico_nombre,
    COUNT(tk.id) AS tickets_asignados,
    GROUP_CONCAT(tk.id ORDER BY tk.id SEPARATOR ', ') AS ids_tickets
FROM tecnicos t
LEFT JOIN tickets tk ON tk.tecnico_id = t.id
GROUP BY t.id, t.codigo, t.nombre
ORDER BY tickets_asignados DESC;

-- Mostrar repuestos con stock bajo
SELECT 
    codigo, 
    nombre, 
    cantidadDisponible, 
    stockMinimo,
    CASE 
        WHEN cantidadDisponible = 0 THEN 'SIN STOCK'
        WHEN cantidadDisponible <= stockMinimo THEN 'STOCK BAJO'
        ELSE 'STOCK NORMAL'
    END AS alerta_stock
FROM repuestos
ORDER BY cantidadDisponible ASC;

-- ============================================================================
-- FIN DEL SCRIPT DE DATOS
-- ============================================================================
