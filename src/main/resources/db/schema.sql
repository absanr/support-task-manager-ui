-- ============================================================================
-- Script SQL para Crear Base de Datos: soporti_db
-- Sistema de Gestión de Tickets de Soporte Técnico
-- Fecha: 27 de octubre de 2025
-- Base de Datos: MySQL 8.0
-- ============================================================================

-- Crear base de datos si no existe
CREATE DATABASE IF NOT EXISTS soporti_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Usar la base de datos
USE soporti_db;

-- ============================================================================
-- TABLA: usuarios
-- Descripción: Usuarios del sistema con autenticación
-- Preparado para Spring Security
-- ============================================================================
CREATE TABLE IF NOT EXISTS usuarios (
    -- Clave primaria
    id BIGINT NOT NULL AUTO_INCREMENT,
    
    -- Credenciales de acceso
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL, -- Contraseña encriptada con BCrypt
    email VARCHAR(100) NOT NULL,
    
    -- Rol y permisos
    rol VARCHAR(50) NOT NULL, -- ADMIN, TECNICO, SUPERVISOR, USER
    
    -- Estado de la cuenta
    activo BOOLEAN DEFAULT TRUE,
    cuentaBloqueada BOOLEAN DEFAULT FALSE,
    intentosFallidos INT DEFAULT 0,
    
    -- Información personal
    nombreCompleto VARCHAR(100),
    avatar VARCHAR(100),
    
    -- Recuperación de contraseña
    tokenRecuperacion VARCHAR(255),
    tokenExpiracion TIMESTAMP NULL,
    
    -- Auditoría
    ultimoAcceso TIMESTAMP NULL,
    ultimoCambioPassword TIMESTAMP NULL,
    fechaCreacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fechaModificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    PRIMARY KEY (id),
    UNIQUE KEY UK_usuario_username (username),
    UNIQUE KEY UK_usuario_email (email),
    
    -- Índices
    INDEX idx_rol (rol),
    INDEX idx_activo (activo),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: tecnicos
-- Descripción: Almacena información de técnicos de soporte
-- Asociado con tabla usuarios para autenticación
-- ============================================================================
CREATE TABLE IF NOT EXISTS tecnicos (
    -- Clave primaria
    id BIGINT NOT NULL AUTO_INCREMENT,
    
    -- Código único del técnico (TEC-001, TEC-002, etc.)
    codigo VARCHAR(20) NOT NULL,
    
    -- Información básica
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    especialidad VARCHAR(50),
    
    -- Relación con usuario (para autenticación)
    usuario_id BIGINT,
    
    -- Nivel profesional
    nivel VARCHAR(50), -- JUNIOR, SEMI_SENIOR, SENIOR, ESPECIALISTA
    
    -- Estado
    activo BOOLEAN DEFAULT TRUE,
    
    -- Información adicional
    avatar VARCHAR(100),
    notas TEXT,
    
    -- Estadísticas
    ticketsAsignados INT DEFAULT 0,
    ticketsResueltos INT DEFAULT 0,
    promedioResolucion DOUBLE,
    
    -- Auditoría
    fechaRegistro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    PRIMARY KEY (id),
    UNIQUE KEY UK_tecnico_codigo (codigo),
    UNIQUE KEY UK_tecnico_email (email),
    UNIQUE KEY UK_tecnico_usuario (usuario_id),
    
    -- Foreign Key hacia usuarios
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE,
    
    -- Índices
    INDEX idx_especialidad (especialidad),
    INDEX idx_nivel (nivel),
    INDEX idx_activo (activo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLA: tickets
-- Descripción: Almacena los tickets de soporte técnico
-- ============================================================================
CREATE TABLE IF NOT EXISTS tickets (
    -- Clave primaria numérica (auto-increment)
    idNumerico BIGINT NOT NULL AUTO_INCREMENT,
    
    -- ID público único (ej: TK-2001)
    id VARCHAR(50) NOT NULL,
    
    -- Información del cliente y equipo
    cliente VARCHAR(100) NOT NULL,
    equipo VARCHAR(100),
    descripcion TEXT NOT NULL,
    
    -- Estado y asignación
    estado VARCHAR(50) NOT NULL,
    tecnico_id BIGINT, -- Relación con tabla tecnicos (futuro)
    tecnicoAsignado VARCHAR(100), -- Campo de compatibilidad (actual)
    cliente_usuario_id BIGINT, -- Relación con usuario cliente (para tracking)
    
    -- Clasificación
    prioridad VARCHAR(20) NOT NULL,
    categoria VARCHAR(50),
    
    -- Control de bloqueos
    bloqueado BOOLEAN DEFAULT FALSE,
    motivoBloqueo TEXT,
    
    -- SLA y fechas
    slaHoras INT NOT NULL,
    fechaInicio DATE,
    fechaLimite DATE,
    fechaFin DATE,
    duracionHoras DOUBLE DEFAULT 0.0,
    
    -- Auditoría
    fechaCreacion DATETIME,
    fechaActualizacion DATETIME,
    
    -- Claves
    PRIMARY KEY (idNumerico),
    UNIQUE KEY UK_ticket_id (id),
    
    -- Foreign Key hacia técnicos (opcional por ahora)
    FOREIGN KEY (tecnico_id) REFERENCES tecnicos(id) ON DELETE SET NULL ON UPDATE CASCADE,
    
    -- Foreign Key hacia usuario cliente (para tracking de clientes)
    FOREIGN KEY (cliente_usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE,
    
    -- Índices para mejorar performance
    INDEX idx_estado (estado),
    INDEX idx_tecnico (tecnicoAsignado),
    INDEX idx_tecnico_id (tecnico_id),
    INDEX idx_cliente_usuario_id (cliente_usuario_id),
    INDEX idx_prioridad (prioridad),
    INDEX idx_categoria (categoria),
    INDEX idx_fechaCreacion (fechaCreacion),
    INDEX idx_estado_tecnico (estado, tecnicoAsignado)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Tickets de soporte técnico';


-- ============================================================================
-- TABLA: historial_ticket
-- Descripción: Almacena el historial de cambios de cada ticket
-- ============================================================================
CREATE TABLE IF NOT EXISTS historial_ticket (
    -- Clave primaria
    id BIGINT NOT NULL AUTO_INCREMENT,
    
    -- Relación con ticket (FK)
    ticket_id BIGINT,
    
    -- Timestamps
    marcaTiempo DATETIME,
    fechaHora DATETIME,
    
    -- Información del cambio
    estadoAnterior VARCHAR(50),
    estadoNuevo VARCHAR(50),
    usuario_id BIGINT, -- Relación con usuario/técnico que hizo el cambio
    usuario VARCHAR(100), -- Nombre legible (compatibilidad)
    nota TEXT,
    
    -- Claves
    PRIMARY KEY (id),
    
    -- Claves foráneas con CASCADE DELETE
    CONSTRAINT FK_historial_ticket 
        FOREIGN KEY (ticket_id) 
        REFERENCES tickets(idNumerico)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    
    CONSTRAINT FK_historial_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    
    -- Índices
    INDEX idx_ticket_id (ticket_id),
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_fechaHora (fechaHora)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Historial de cambios de tickets';


-- ============================================================================
-- TABLA: transicion_estado
-- Descripción: Registra las transiciones de estado en el flujo de trabajo
-- ============================================================================
CREATE TABLE IF NOT EXISTS transicion_estado (
    -- Clave primaria
    id BIGINT NOT NULL AUTO_INCREMENT,
    
    -- Relación con ticket (FK)
    ticket_id BIGINT,
    
    -- Información de la transición
    fecha DATETIME NOT NULL,
    estadoOrigen VARCHAR(50),
    estadoDestino VARCHAR(50),
    usuario_id BIGINT, -- Relación con usuario/técnico que hizo la transición
    usuario VARCHAR(100), -- Nombre legible (compatibilidad)
    comentario TEXT,
    
    -- Claves
    PRIMARY KEY (id),
    
    -- Claves foráneas con CASCADE DELETE
    CONSTRAINT FK_transicion_ticket 
        FOREIGN KEY (ticket_id) 
        REFERENCES tickets(idNumerico)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    
    CONSTRAINT FK_transicion_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    
    -- Índices
    INDEX idx_ticket_id (ticket_id),
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_fecha (fecha),
    INDEX idx_estado_destino (estadoDestino)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Transiciones de estado del workflow';


-- ============================================================================
-- TABLA: ticket_etiquetas
-- Descripción: Tabla intermedia para etiquetas de tickets (Many-to-Many)
-- ============================================================================
CREATE TABLE IF NOT EXISTS ticket_etiquetas (
    -- Relación con ticket
    ticket_idNumerico BIGINT NOT NULL,
    
    -- Etiqueta
    etiquetas VARCHAR(255),
    
    -- Clave foránea con CASCADE DELETE
    CONSTRAINT FK_etiquetas_ticket 
        FOREIGN KEY (ticket_idNumerico) 
        REFERENCES tickets(idNumerico)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    
    -- Índice para búsquedas rápidas
    INDEX idx_ticket_id (ticket_idNumerico),
    INDEX idx_etiqueta (etiquetas)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Etiquetas asociadas a tickets';


-- ============================================================================
-- TABLA: repuestos
-- Descripción: Inventario de repuestos y piezas
-- ============================================================================
CREATE TABLE IF NOT EXISTS repuestos (
    -- Clave primaria numérica (auto-increment)
    id BIGINT NOT NULL AUTO_INCREMENT,
    
    -- Código único del repuesto (ej: REP-001, CPU-042)
    codigo VARCHAR(20) NOT NULL,
    
    -- Información del repuesto
    nombre VARCHAR(150) NOT NULL,
    categoria VARCHAR(50),
    
    -- Inventario
    cantidadDisponible INT NOT NULL DEFAULT 0,
    stockMinimo INT NOT NULL DEFAULT 3,
    ubicacion VARCHAR(100),
    
    -- Precio
    precioUnitario DECIMAL(10,2) DEFAULT 0.00,
    
    -- Auditoría
    fechaCreacion DATETIME,
    fechaActualizacion DATETIME,
    
    -- Claves
    PRIMARY KEY (id),
    UNIQUE KEY UK_repuesto_codigo (codigo),
    
    -- Índices para mejorar performance
    INDEX idx_categoria (categoria),
    INDEX idx_stock (cantidadDisponible),
    INDEX idx_ubicacion (ubicacion),
    INDEX idx_categoria_stock (categoria, cantidadDisponible)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Inventario de repuestos y piezas';


-- ============================================================================
-- VISTAS (Opcional - para consultas frecuentes)
-- ============================================================================

-- Vista: Tickets con información resumida
CREATE OR REPLACE VIEW vista_tickets_resumen AS
SELECT 
    t.id,
    t.cliente,
    t.equipo,
    t.estado,
    t.prioridad,
    t.categoria,
    t.tecnicoAsignado,
    t.fechaCreacion,
    t.slaHoras,
    t.bloqueado,
    COUNT(DISTINCT ht.id) AS cantidad_cambios,
    COUNT(DISTINCT te.id) AS cantidad_transiciones
FROM tickets t
LEFT JOIN historial_ticket ht ON t.idNumerico = ht.ticket_id
LEFT JOIN transicion_estado te ON t.idNumerico = te.ticket_id
GROUP BY t.idNumerico;


-- Vista: Repuestos con stock bajo
CREATE OR REPLACE VIEW vista_repuestos_stock_bajo AS
SELECT 
    r.codigo,
    r.nombre,
    r.categoria,
    r.cantidadDisponible,
    r.stockMinimo,
    r.ubicacion,
    r.precioUnitario,
    (r.stockMinimo - r.cantidadDisponible) AS unidades_faltantes
FROM repuestos r
WHERE r.cantidadDisponible <= r.stockMinimo
ORDER BY r.cantidadDisponible ASC;


-- Vista: Estadísticas de tickets por estado
CREATE OR REPLACE VIEW vista_estadisticas_tickets AS
SELECT 
    estado,
    COUNT(*) AS cantidad,
    COUNT(DISTINCT tecnicoAsignado) AS tecnicos_asignados,
    AVG(slaHoras) AS promedio_sla,
    AVG(duracionHoras) AS promedio_duracion
FROM tickets
GROUP BY estado
ORDER BY cantidad DESC;


-- ============================================================================
-- PROCEDIMIENTOS ALMACENADOS (Opcional)
-- ============================================================================

-- Procedimiento: Crear un nuevo ticket con ID secuencial
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_crear_ticket_secuencial(
    IN p_cliente VARCHAR(100),
    IN p_equipo VARCHAR(100),
    IN p_descripcion TEXT,
    IN p_estado VARCHAR(50),
    IN p_prioridad VARCHAR(20),
    IN p_categoria VARCHAR(50),
    IN p_slaHoras INT,
    OUT p_nuevo_id VARCHAR(50)
)
BEGIN
    DECLARE v_ultimo_numero INT;
    DECLARE v_nuevo_numero INT;
    
    -- Obtener el último número de ticket
    SELECT COALESCE(MAX(CAST(SUBSTRING(id, 4) AS UNSIGNED)), 2000) 
    INTO v_ultimo_numero
    FROM tickets
    WHERE id LIKE 'TK-%';
    
    -- Calcular el nuevo número
    SET v_nuevo_numero = v_ultimo_numero + 1;
    SET p_nuevo_id = CONCAT('TK-', v_nuevo_numero);
    
    -- Insertar el nuevo ticket
    INSERT INTO tickets (
        id, cliente, equipo, descripcion, estado, prioridad, 
        categoria, slaHoras, fechaCreacion, bloqueado
    ) VALUES (
        p_nuevo_id, p_cliente, p_equipo, p_descripcion, p_estado, 
        p_prioridad, p_categoria, p_slaHoras, NOW(), FALSE
    );
END //
DELIMITER ;


-- Procedimiento: Actualizar stock de repuesto
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS sp_actualizar_stock_repuesto(
    IN p_codigo VARCHAR(20),
    IN p_cantidad INT,
    IN p_operacion VARCHAR(10)  -- 'ADD' o 'SUBTRACT'
)
BEGIN
    DECLARE v_stock_actual INT;
    
    -- Obtener stock actual
    SELECT cantidadDisponible INTO v_stock_actual
    FROM repuestos
    WHERE codigo = p_codigo;
    
    -- Actualizar según operación
    IF p_operacion = 'ADD' THEN
        UPDATE repuestos 
        SET cantidadDisponible = cantidadDisponible + p_cantidad,
            fechaActualizacion = NOW()
        WHERE codigo = p_codigo;
    ELSEIF p_operacion = 'SUBTRACT' THEN
        IF v_stock_actual >= p_cantidad THEN
            UPDATE repuestos 
            SET cantidadDisponible = cantidadDisponible - p_cantidad,
                fechaActualizacion = NOW()
            WHERE codigo = p_codigo;
        ELSE
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Stock insuficiente';
        END IF;
    END IF;
END //
DELIMITER ;


-- ============================================================================
-- TRIGGERS (Opcional - para auditoría automática)
-- ============================================================================

-- Trigger: Actualizar fechaActualizacion en tickets
DELIMITER //
CREATE TRIGGER IF NOT EXISTS trg_tickets_before_update
BEFORE UPDATE ON tickets
FOR EACH ROW
BEGIN
    SET NEW.fechaActualizacion = NOW();
END //
DELIMITER ;


-- Trigger: Actualizar fechaActualizacion en repuestos
DELIMITER //
CREATE TRIGGER IF NOT EXISTS trg_repuestos_before_update
BEFORE UPDATE ON repuestos
FOR EACH ROW
BEGIN
    SET NEW.fechaActualizacion = NOW();
END //
DELIMITER ;


-- Trigger: Registrar transición de estado automáticamente
DELIMITER //
CREATE TRIGGER IF NOT EXISTS trg_tickets_after_update_estado
AFTER UPDATE ON tickets
FOR EACH ROW
BEGIN
    IF OLD.estado != NEW.estado THEN
        INSERT INTO transicion_estado (ticket_id, fecha, estadoOrigen, estadoDestino, usuario)
        VALUES (NEW.idNumerico, NOW(), OLD.estado, NEW.estado, 'Sistema');
    END IF;
END //
DELIMITER ;


-- ============================================================================
-- ÍNDICES ADICIONALES PARA OPTIMIZACIÓN
-- ============================================================================

-- Índice full-text para búsquedas en descripción de tickets
ALTER TABLE tickets 
ADD FULLTEXT INDEX idx_fulltext_descripcion (descripcion);

-- Índice full-text para búsquedas en nombre de repuestos
ALTER TABLE repuestos 
ADD FULLTEXT INDEX idx_fulltext_nombre (nombre);


-- ============================================================================
-- COMENTARIOS EN COLUMNAS (Para documentación)
-- ============================================================================

ALTER TABLE tickets 
    MODIFY COLUMN idNumerico BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Clave primaria numérica',
    MODIFY COLUMN id VARCHAR(50) NOT NULL COMMENT 'ID público único (TK-2001)',
    MODIFY COLUMN estado VARCHAR(50) NOT NULL COMMENT 'Estado actual del ticket',
    MODIFY COLUMN slaHoras INT NOT NULL COMMENT 'Horas del SLA (Service Level Agreement)';

ALTER TABLE repuestos 
    MODIFY COLUMN codigo VARCHAR(20) NOT NULL COMMENT 'Código único del repuesto (REP-001)',
    MODIFY COLUMN cantidadDisponible INT NOT NULL DEFAULT 0 COMMENT 'Cantidad en stock',
    MODIFY COLUMN stockMinimo INT NOT NULL DEFAULT 3 COMMENT 'Stock mínimo antes de alerta';


-- ============================================================================
-- INFORMACIÓN DEL ESQUEMA
-- ============================================================================

SELECT 
    'Script SQL ejecutado correctamente' AS mensaje,
    DATABASE() AS base_datos,
    NOW() AS fecha_ejecucion,
    VERSION() AS version_mysql;

-- Mostrar tablas creadas
SHOW TABLES;

-- ============================================================================
-- FIN DEL SCRIPT
-- ============================================================================
