-- Script de creación de base de datos normalizada (3FN) para PuntoGráfico

CREATE DATABASE IF NOT EXISTS puntografico_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE puntografico_db;

CREATE TABLE IF NOT EXISTS tipo_trabajo (
    nombre VARCHAR(20) NOT NULL,
    PRIMARY KEY (nombre)
);

INSERT IGNORE INTO tipo_trabajo (nombre)
VALUES ('Tarjetas'), ('Pendón'), ('Polera');

CREATE TABLE IF NOT EXISTS estado_trabajo (
    nombre VARCHAR(25) NOT NULL,
    orden INT NOT NULL UNIQUE,
    PRIMARY KEY (nombre)
);

INSERT IGNORE INTO estado_trabajo (nombre, orden)
VALUES
    ('En espera', 1),
    ('En producción', 2),
    ('Terminado', 3),
    ('Entregado', 4);

CREATE TABLE IF NOT EXISTS cliente (
    id INT NOT NULL AUTO_INCREMENT,
    nombre_empresa VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_cliente_correo (correo)
);

CREATE TABLE IF NOT EXISTS trabajo_impresion (
    codigo VARCHAR(10) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    estado VARCHAR(25) NOT NULL,
    cliente_id INT NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    dias_plazo INT NOT NULL,
    cantidad INT NULL,
    papel VARCHAR(20) NULL,
    personalizacion VARCHAR(255) NULL,
    ancho_metros DOUBLE NULL,
    alto_metros DOUBLE NULL,
    tamano_estampado VARCHAR(20) NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_trabajo_tipo FOREIGN KEY (tipo) REFERENCES tipo_trabajo (nombre),
    CONSTRAINT fk_trabajo_estado FOREIGN KEY (estado) REFERENCES estado_trabajo (nombre),
    CONSTRAINT fk_trabajo_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
);

-- Datos ficticios iniciales de prueba (C8)
INSERT IGNORE INTO cliente (id, nombre_empresa, telefono, correo) VALUES
    (1, 'Panadería Trigo Ficticio', '911112222', 'contacto@trigoficticio.example'),
    (2, 'Café Bruma Austral', '933334444', 'pedidos@brumaficticia.example');

INSERT IGNORE INTO trabajo_impresion
    (codigo, tipo, estado, cliente_id, descripcion, dias_plazo, cantidad, papel, personalizacion, ancho_metros, alto_metros, tamano_estampado)
VALUES
    ('TAR-014', 'Tarjetas', 'En espera', 1, 'Tarjetas corporativas doble cara', 5, 500, 'opalina', 'Logo dorado frontal', NULL, NULL, NULL),
    ('PEN-003', 'Pendón', 'En producción', 2, 'Pendón exterior vitrina', 3, NULL, NULL, NULL, 1.5, 2.0, NULL),
    ('POL-007', 'Polera', 'Terminado', 1, 'Poleras evento aniversario', 7, 10, NULL, 'Estampado espalda evento', NULL, NULL, 'mediano');
