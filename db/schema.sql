-- =====================================================================
--  Modulo de Inventario de Activos Tecnologicos - Script MariaDB
--  Creacion de base de datos, tablas, indices y datos iniciales.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS inventory_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE inventory_db;

-- ---------------------------------------------------------------------
--  Usuario de aplicacion (ajustar credenciales segun entorno)
-- ---------------------------------------------------------------------
-- CREATE USER IF NOT EXISTS 'inventory'@'%' IDENTIFIED BY 'inventory';
-- GRANT ALL PRIVILEGES ON inventory_db.* TO 'inventory'@'%';
-- FLUSH PRIVILEGES;

-- ---------------------------------------------------------------------
--  Tabla: users
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    username VARCHAR(60)  NOT NULL,
    password VARCHAR(100) NOT NULL,
    role     VARCHAR(20)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'USER'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Tabla: categories (catalogo maestro)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    prefix_code VARCHAR(3)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_categories_name UNIQUE (name),
    CONSTRAINT uk_categories_prefix UNIQUE (prefix_code)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Tabla: assets (registros transaccionales)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS assets (
    id               VARCHAR(36)   NOT NULL,             -- UUID (identificador tecnico)
    inventory_folio  VARCHAR(30)   NOT NULL,             -- Folio de negocio [PREFIJO]-[ANIO]-[CONSECUTIVO]
    serial_number    VARCHAR(60)   NOT NULL,
    brand_model      VARCHAR(120)  NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    acquisition_cost DECIMAL(15,2) NOT NULL,
    created_at       DATETIME      NOT NULL,
    category_id      BIGINT        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_assets_folio  UNIQUE (inventory_folio),
    CONSTRAINT uk_assets_serial UNIQUE (serial_number),
    CONSTRAINT fk_assets_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT chk_assets_status CHECK (status IN ('DISPONIBLE', 'ASIGNADO', 'EN_MANTENIMIENTO', 'BAJA')),
    CONSTRAINT chk_assets_cost CHECK (acquisition_cost >= 0)
) ENGINE = InnoDB;

-- Indices para optimizar los filtros de busqueda mas frecuentes.
CREATE INDEX idx_assets_status      ON assets (status);
CREATE INDEX idx_assets_category    ON assets (category_id);
CREATE INDEX idx_assets_brand_model ON assets (brand_model);
CREATE INDEX idx_assets_cost        ON assets (acquisition_cost);

-- ---------------------------------------------------------------------
--  Datos iniciales
-- ---------------------------------------------------------------------

-- NOTA sobre usuarios:
--   Los usuarios de prueba (admin / user) se crean automaticamente al
--   iniciar la aplicacion (clase DataInitializer) con contrasenas cifradas
--   en BCrypt: admin -> admin123 | user -> user123.
--   Se hace por codigo para garantizar un hash BCrypt valido y evitar
--   inconsistencias entre entornos. Si prefiere insertarlos por SQL,
--   genere el hash con un BCryptPasswordEncoder y sustituya el valor.

-- Categorias base del catalogo maestro (idempotente).
INSERT INTO categories (name, prefix_code) VALUES
    ('Laptop',  'LAP'),
    ('Monitor', 'MON'),
    ('Celular', 'CEL')
ON DUPLICATE KEY UPDATE name = name;
