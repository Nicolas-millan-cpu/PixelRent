CREATE DATABASE IF NOT EXISTS pixelrent
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE pixelrent;

CREATE TABLE IF NOT EXISTS cliente (
    id INT NOT NULL AUTO_INCREMENT,
    rut VARCHAR(10) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cliente_rut (rut),
    CONSTRAINT chk_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS arriendo (
    id INT NOT NULL AUTO_INCREMENT,
    codigo CHAR(7) NOT NULL,
    dias INT NOT NULL,
    estado ENUM('Reservado', 'Entregado', 'Devuelto') NOT NULL DEFAULT 'Reservado',
    cliente_id INT NOT NULL,
    tipo ENUM('Consola', 'Juego') NOT NULL,
    costo_base INT NOT NULL DEFAULT 0,
    descuento INT NOT NULL DEFAULT 0,
    costo_final INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_arriendo_codigo (codigo),
    KEY idx_arriendo_cliente (cliente_id),
    CONSTRAINT fk_arriendo_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_arriendo_codigo CHECK (codigo REGEXP '^AR-[0-9]{4}$'),
    CONSTRAINT chk_arriendo_dias CHECK (dias BETWEEN 1 AND 14),
    CONSTRAINT chk_arriendo_costos CHECK (costo_base >= 0 AND descuento >= 0 AND costo_final >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS arriendo_consola (
    arriendo_id INT NOT NULL,
    modelo ENUM('PS5', 'Xbox', 'Switch') NOT NULL,
    cantidad_controles INT NOT NULL,
    PRIMARY KEY (arriendo_id),
    CONSTRAINT fk_consola_arriendo FOREIGN KEY (arriendo_id)
        REFERENCES arriendo(id) ON DELETE CASCADE,
    CONSTRAINT chk_consola_controles CHECK (cantidad_controles BETWEEN 1 AND 4)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS arriendo_juego (
    arriendo_id INT NOT NULL,
    titulo VARCHAR(50) NOT NULL,
    categoria ENUM('Estreno', 'Clásico') NOT NULL,
    PRIMARY KEY (arriendo_id),
    CONSTRAINT fk_juego_arriendo FOREIGN KEY (arriendo_id)
        REFERENCES arriendo(id) ON DELETE CASCADE
) ENGINE=InnoDB;
