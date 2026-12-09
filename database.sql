-- =====================================================================
-- TP Integrador Final - Sistema de Prestamo de Herramientas
-- Base de datos: MySQL 8.x / MariaDB 10.6+
--
-- INSTALACION INICIAL - seguro de re-ejecutar
--
--   Consola:     mysql -u root -p < database.sql
--   phpMyAdmin:  Importar este archivo (crea la base si no existe)
--
-- Que hace:
--   - Crea la base prestamos_herramientas si no existe
--   - Crea las tablas, los indices y la vista solo si no existen
--   - Carga los datos de prueba sin duplicarlos ni pisar datos existentes
--
-- Que NO hace:
--   - No elimina tablas ni datos existentes
--
-- Para volver a empezar de cero durante las pruebas:
--   ejecutar reset_pruebas.sql y despues volver a ejecutar este archivo
--
-- Nota: como las tablas se crean solo si no existen, un cambio posterior en
-- la estructura (una columna nueva, por ejemplo) no se aplica solo. En ese
-- caso corresponde escribir el ALTER necesario o recrear la base en un
-- entorno de prueba.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS prestamos_herramientas
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE prestamos_herramientas;

-- ---------------------------------------------------------------------
-- Usuario de la aplicacion (opcional, descomentar y ajustar la clave)
-- ---------------------------------------------------------------------
-- CREATE USER IF NOT EXISTS 'prestamos_app'@'%' IDENTIFIED BY 'CAMBIAR_ESTA_CLAVE';
-- GRANT ALL PRIVILEGES ON prestamos_herramientas.* TO 'prestamos_app'@'%';
-- FLUSH PRIVILEGES;

-- ---------------------------------------------------------------------
-- 1. Seguridad: roles y empleados
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS rol (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(30)  NOT NULL UNIQUE,
    descripcion VARCHAR(150)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS empleado (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80)  NOT NULL,
    apellido  VARCHAR(80)  NOT NULL,
    email     VARCHAR(120) NOT NULL UNIQUE,
    username  VARCHAR(60)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    activo    BOOLEAN      NOT NULL DEFAULT TRUE,
    rol_id    BIGINT       NOT NULL,
    INDEX idx_empleado_rol (rol_id),
    CONSTRAINT fk_empleado_rol FOREIGN KEY (rol_id) REFERENCES rol (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 2. Clientes
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cliente (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(80),
    apellido      VARCHAR(80),
    razon_social  VARCHAR(150),
    cuit          VARCHAR(13)  NOT NULL UNIQUE,
    telefono      VARCHAR(30),
    email         VARCHAR(120),
    direccion     VARCHAR(200),
    tipo_cliente  VARCHAR(20)  NOT NULL,
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_alta    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_cliente_tipo CHECK (tipo_cliente IN ('PARTICULAR', 'EMPRESA', 'OBRA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 3. Catalogo de herramientas
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categoria (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(60)  NOT NULL UNIQUE,
    descripcion VARCHAR(200)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS herramienta (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(100)  NOT NULL,
    descripcion    VARCHAR(255),
    marca          VARCHAR(60),
    modelo         VARCHAR(60),
    precio_por_dia DECIMAL(12,2) NOT NULL,
    cantidad_total INT           NOT NULL,
    estado         VARCHAR(25)   NOT NULL DEFAULT 'DISPONIBLE',
    categoria_id   BIGINT        NOT NULL,
    INDEX idx_herramienta_categoria (categoria_id),
    CONSTRAINT ck_herramienta_precio CHECK (precio_por_dia > 0),
    CONSTRAINT ck_herramienta_stock  CHECK (cantidad_total >= 0),
    CONSTRAINT ck_herramienta_estado CHECK (estado IN ('DISPONIBLE', 'EN_MANTENIMIENTO', 'FUERA_DE_SERVICIO')),
    CONSTRAINT fk_herramienta_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 4. Prestamos (cabecera + detalle)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prestamo (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_id        BIGINT        NOT NULL,
    empleado_id       BIGINT        NOT NULL,
    fecha_inicio      DATE          NOT NULL,
    cantidad_dias     INT           NOT NULL,
    fecha_vencimiento DATE          NOT NULL,
    fecha_devolucion  DATE          NULL,
    estado            VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    importe_total     DECIMAL(12,2) NOT NULL DEFAULT 0,
    observaciones     VARCHAR(255),
    INDEX idx_prestamo_cliente (cliente_id),
    INDEX idx_prestamo_estado  (estado),
    INDEX idx_prestamo_fechas  (fecha_inicio, fecha_vencimiento),
    CONSTRAINT ck_prestamo_dias    CHECK (cantidad_dias > 0),
    CONSTRAINT ck_prestamo_estado  CHECK (estado IN ('ACTIVO', 'DEVUELTO', 'CANCELADO')),
    CONSTRAINT ck_prestamo_importe CHECK (importe_total >= 0),
    CONSTRAINT fk_prestamo_cliente  FOREIGN KEY (cliente_id)  REFERENCES cliente (id),
    CONSTRAINT fk_prestamo_empleado FOREIGN KEY (empleado_id) REFERENCES empleado (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS detalle_prestamo (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    prestamo_id     BIGINT        NOT NULL,
    herramienta_id  BIGINT        NOT NULL,
    cantidad        INT           NOT NULL,
    precio_por_dia  DECIMAL(12,2) NOT NULL,  -- snapshot del precio al momento del prestamo
    subtotal        DECIMAL(12,2) NOT NULL,  -- cantidad * precio_por_dia * cantidad_dias
    INDEX idx_detalle_herramienta (herramienta_id),
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_detalle_precio   CHECK (precio_por_dia > 0),
    CONSTRAINT ck_detalle_subtotal CHECK (subtotal >= 0),
    CONSTRAINT uk_detalle_prestamo_herramienta UNIQUE (prestamo_id, herramienta_id),
    CONSTRAINT fk_detalle_prestamo    FOREIGN KEY (prestamo_id)    REFERENCES prestamo (id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_herramienta FOREIGN KEY (herramienta_id) REFERENCES herramienta (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 5. Vista de stock
--    disponible = cantidad_total - unidades en prestamos ACTIVOS
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW v_stock AS
SELECT h.id AS herramienta_id,
       h.nombre,
       h.cantidad_total,
       COALESCE(SUM(CASE WHEN p.estado = 'ACTIVO' THEN d.cantidad ELSE 0 END), 0) AS cantidad_prestada,
       h.cantidad_total
         - COALESCE(SUM(CASE WHEN p.estado = 'ACTIVO' THEN d.cantidad ELSE 0 END), 0) AS cantidad_disponible,
       h.estado
FROM herramienta h
LEFT JOIN detalle_prestamo d ON d.herramienta_id = h.id
LEFT JOIN prestamo p         ON p.id = d.prestamo_id
GROUP BY h.id, h.nombre, h.cantidad_total, h.estado;

-- =====================================================================
-- DATOS DE PRUEBA
-- Se cargan con identificadores fijos y con INSERT IGNORE para que,
-- si los datos ya existen, no se dupliquen ni se modifiquen.
-- ATENCION: INSERT IGNORE tambien omite filas que violen una restriccion,
-- por eso se usa solo en estos datos de prueba controlados.
-- =====================================================================

INSERT IGNORE INTO rol (id, nombre, descripcion) VALUES
  (1, 'ADMIN',    'Acceso total: empleados, roles, estadisticas e historicos'),
  (2, 'EMPLEADO', 'Operaciones del dia a dia: clientes, herramientas, prestamos y devoluciones');

-- ATENCION: {noop}admin123 es SOLO para desarrollo con el PasswordEncoder por defecto
-- de Spring Security (DelegatingPasswordEncoder).
-- Si definis un bean BCryptPasswordEncoder, reemplazar por un hash BCrypt generado
-- con:  new BCryptPasswordEncoder().encode("admin123")
INSERT IGNORE INTO empleado (id, nombre, apellido, email, username, password, activo, rol_id) VALUES
  (1, 'Ana',   'Torres',  'ana.torres@prestamos.com',    'admin',    '{noop}admin123',   TRUE, 1),
  (2, 'Lucas', 'Benitez', 'lucas.benitez@prestamos.com', 'empleado', '{noop}empleado123', TRUE, 2);

INSERT IGNORE INTO categoria (id, nombre, descripcion) VALUES
  (1, 'Perforacion', 'Taladros, rotomartillos, percutores'),
  (2, 'Corte',       'Amoladoras, sierras, tronzadoras'),
  (3, 'Lijado',      'Lijadoras orbitales y de banda'),
  (4, 'Soldadura',   'Soldadoras de arco e inverter'),
  (5, 'Limpieza',    'Hidrolavadoras y aspiradoras'),
  (6, 'Neumatica',   'Compresores y accesorios'),
  (7, 'Mezcla',      'Mezcladoras de pintura y mortero'),
  (8, 'Energia',     'Generadores y grupos electrogenos'),
  (9, 'Acceso',      'Escaleras y andamios');

INSERT IGNORE INTO herramienta (id, nombre, descripcion, marca, modelo, precio_por_dia, cantidad_total, estado, categoria_id) VALUES
  (1,  'Taladro percutor',   'Taladro percutor 550W con maletin',     'Bosch',    'GSB 550',  5000.00, 5, 'DISPONIBLE', 1),
  (2,  'Amoladora angular',  'Amoladora 720W disco 115mm',            'Makita',   'GA4030',   4000.00, 4, 'DISPONIBLE', 2),
  (3,  'Rotomartillo',       'Rotomartillo SDS-Plus 800W',            'Bosch',    'GBH 2-26', 7500.00, 3, 'DISPONIBLE', 1),
  (4,  'Lijadora orbital',   'Lijadora orbital 240W base 110x100mm',  'DeWalt',   'DWE6411',  3500.00, 2, 'DISPONIBLE', 3),
  (5,  'Soldadora inverter', 'Soldadora 200A electrode',              'Lusqtoff', 'SOL-200',  6000.00, 2, 'DISPONIBLE', 4),
  (6,  'Hidrolavadora',      'Hidrolavadora 2000W 145 bar',           'Karcher',  'K5',       8000.00, 3, 'DISPONIBLE', 5),
  (7,  'Compresor',          'Compresor 2HP tanque 50L',              'Gamma',    'G1950',    6500.00, 2, 'DISPONIBLE', 6),
  (8,  'Mezcladora',         'Mezcladora de pintura 1300W',           'Lusqtoff', 'MZ-1300',  9000.00, 2, 'DISPONIBLE', 7),
  (9,  'Generador',          'Generador naftero 3kW arranque manual', 'Honda',    'EU30i',   15000.00, 1, 'DISPONIBLE', 8),
  (10, 'Escalera',           'Escalera de aluminio 6 peldaños',       'Genrod',   'E6',       3000.00, 6, 'DISPONIBLE', 9);

INSERT IGNORE INTO cliente (id, nombre, apellido, razon_social, cuit, telefono, email, direccion, tipo_cliente, activo) VALUES
  (1, 'Juan',  'Perez', NULL,                         '20-24123456-3', '11-4455-1122', 'juan.perez@mail.com',         'Av. Rivadavia 1234, CABA',          'PARTICULAR', TRUE),
  (2, 'Maria', 'Gomez', NULL,                         '27-30567890-4', '11-5566-7788', 'maria.gomez@mail.com',        'Calle 50 N 780, La Plata',          'PARTICULAR', TRUE),
  (3, NULL,    NULL,    'Construcciones Del Sur SRL', '30-71234567-8', '11-4000-9090', 'compras@delsur.com.ar',       'Ruta 3 Km 45, Gonzalez Catan',      'EMPRESA',    TRUE),
  (4, NULL,    NULL,    'Obra Norte SA',              '30-70987654-1', '11-4788-2211', 'administracion@obranorte.com', 'Colectora Panamericana 2200, Pilar', 'OBRA',       TRUE);

-- Prestamo de ejemplo: el mismo caso del enunciado (3 dias)
INSERT IGNORE INTO prestamo (id, cliente_id, empleado_id, fecha_inicio, cantidad_dias, fecha_vencimiento,
                              fecha_devolucion, estado, importe_total, observaciones)
VALUES (1, 1, 2, '2026-11-20', 3, '2026-11-23', NULL, 'ACTIVO', 45000.00, 'Prestamo de ejemplo del enunciado');

-- Detalle: 1 taladro x 5000 x 3 = 15000 | 1 amoladora x 4000 x 3 = 12000 | 2 escaleras x 3000 x 3 = 18000
INSERT IGNORE INTO detalle_prestamo (id, prestamo_id, herramienta_id, cantidad, precio_por_dia, subtotal) VALUES
  (1, 1, 1,  1, 5000.00, 15000.00),
  (2, 1, 2,  1, 4000.00, 12000.00),
  (3, 1, 10, 2, 3000.00, 18000.00);

-- =====================================================================
-- VERIFICACION (ejecutar aparte, opcional)
-- =====================================================================
-- SHOW TABLES;            -- deben aparecer 7 tablas + la vista v_stock
-- SELECT * FROM v_stock;  -- taladro: 5 total, 1 prestado, 4 disponible
-- SELECT (SELECT COUNT(*) FROM cliente)    AS clientes,
--        (SELECT COUNT(*) FROM herramienta) AS herramientas,
--        (SELECT COUNT(*) FROM prestamo)    AS prestamos;
-- SELECT p.id, p.importe_total,
--        (SELECT SUM(subtotal) FROM detalle_prestamo d WHERE d.prestamo_id = p.id) AS suma_detalle
--   FROM prestamo p;      -- importe_total y suma_detalle deben coincidir (45000.00)
