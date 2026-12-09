DROP DATABASE IF EXISTS ruta_limpia;
CREATE DATABASE ruta_limpia;
USE ruta_limpia;

CREATE TABLE contratante (
                             codigo VARCHAR(8)   NOT NULL PRIMARY KEY,
                             nombre VARCHAR(100) NOT NULL,
                             correo VARCHAR(120) NOT NULL
);

CREATE TABLE orden_limpieza (
                                codigo             VARCHAR(8)   NOT NULL PRIMARY KEY,
                                descripcion        VARCHAR(255) NOT NULL,
                                cantidad_visitas   INT          NOT NULL,
                                estado             VARCHAR(20)  NOT NULL,
                                codigo_contratante VARCHAR(8)   NOT NULL,
                                FOREIGN KEY (codigo_contratante) REFERENCES contratante (codigo)
);

CREATE TABLE limpieza_vidrios (
                                  codigo           VARCHAR(8)  NOT NULL PRIMARY KEY,
                                  metros_cuadrados INT         NOT NULL,
                                  acceso           VARCHAR(10) NOT NULL,
                                  FOREIGN KEY (codigo) REFERENCES orden_limpieza (codigo)
);

CREATE TABLE limpieza_tapices (
                                  codigo      VARCHAR(8)  NOT NULL PRIMARY KEY,
                                  material    VARCHAR(10) NOT NULL,
                                  tratamiento VARCHAR(10) NOT NULL,
                                  FOREIGN KEY (codigo) REFERENCES orden_limpieza (codigo)
);

INSERT INTO contratante VALUES
                            ('ENT-0001', 'Cliente Demo',        'demo@correo.cl'),
                            ('ENT-0002', 'Edificio Los Aromos', 'aromos@correo.cl'),
                            ('ENT-0003', 'Oficinas Central',    'central@correo.cl');

INSERT INTO orden_limpieza VALUES
                               ('LIM-0001', 'Ventanales del frente',  2, 'Pendiente',  'ENT-0001'),
                               ('LIM-0002', 'Sillones del living',    3, 'Pendiente',  'ENT-0001'),
                               ('LIM-0003', 'Ventanas de oficinas',   1, 'En proceso', 'ENT-0002'),
                               ('LIM-0004', 'Alfombras de recepción', 4, 'Finalizada', 'ENT-0003');

INSERT INTO limpieza_vidrios VALUES
                                 ('LIM-0001', 10, 'especial'),
                                 ('LIM-0003', 25, 'normal');

INSERT INTO limpieza_tapices VALUES
                                 ('LIM-0002', 'cuero', 'profundo'),
                                 ('LIM-0004', 'tela',  'normal');

CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'Alumno2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON ruta_limpia.* TO 'alumno_java'@'localhost';