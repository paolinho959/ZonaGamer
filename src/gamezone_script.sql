CREATE DATABASE gamezone;

USE gamezone;
DROP TABLE IF EXISTS arriendo;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS estado;

CREATE TABLE estado (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE cliente (
                         rut VARCHAR(12) PRIMARY KEY,
                         nombre VARCHAR(100) NOT NULL,
                         telefono VARCHAR(15) NOT NULL
);

CREATE TABLE arriendo (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          codigo VARCHAR(20) NOT NULL UNIQUE,
                          fecha_arriendo DATE NOT NULL,
                          dias_arriendo INT NOT NULL,
                          estado_id INT NOT NULL,
                          tipo_arriendo VARCHAR(30) NOT NULL,
                          modelo_equipo VARCHAR(60) NOT NULL,
                          controles_extra INT,
                          incluye_juegos_extra BOOLEAN,
                          valor_total INT NOT NULL,
                          cliente_rut VARCHAR(12) NOT NULL,
                          FOREIGN KEY (cliente_rut) REFERENCES cliente(rut),
                          FOREIGN KEY (estado_id) REFERENCES estado(id)
);


INSERT INTO estado (nombre) VALUES
                                ('PENDIENTE'),
                                ('ACTIVO'),
                                ('FINALIZADO');

INSERT INTO cliente (rut, nombre, telefono) VALUES
                                                ('12345678-9', 'Maria Perez', '912345678'),
                                                ('98765432-1', 'Juan Soto', '987654321');

INSERT INTO arriendo
(codigo, fecha_arriendo, dias_arriendo, estado_id, tipo_arriendo, modelo_equipo,
 controles_extra, incluye_juegos_extra, valor_total, cliente_rut) VALUES
                                                                      ('A001', '2026-12-20', 3, 1, 'Consola', 'PlayStation 5', 2, NULL, 42000, '12345678-9'),
                                                                      ('A002', '2026-12-22', 2, 1, 'Realidad Virtual', 'Meta Quest 3', NULL, TRUE, 34000, '98765432-1');
