-- ============================================
-- GESTIÓN PARQUE DE ATRACCIONES
-- Base de datos: programacion
-- Usuario: programacion
-- ============================================

USE programacion;

DROP TABLE IF EXISTS atracciones;

CREATE TABLE atracciones (
    id         INT           PRIMARY KEY AUTO_INCREMENT,
    nombre     VARCHAR(100)  NOT NULL,
    tipo       VARCHAR(50)   NOT NULL,
    zona       VARCHAR(50)   NOT NULL,
    capacidad  INT           NOT NULL,
    precio     DECIMAL(10,2) NOT NULL
);

-- ============================================
-- registros de ejemplo
-- ============================================
INSERT INTO atracciones (nombre, tipo, zona, capacidad, precio) VALUES
    ('Montaña Rusa Infernal', 'Adrenalina',  'Zona Norte',   24, 8.50),
    ('Tren del Terror',       'Terror',      'Zona Este',    16, 6.00),
    ('Carrusel Mágico',       'Familiar',    'Zona Central', 40, 3.50),
    ('Caída Libre Extrema',   'Adrenalina',  'Zona Norte',   8,  9.00),
    ('Río Bravo',             'Agua',        'Zona Sur',     20, 5.75);