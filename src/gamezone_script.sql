CREATE DATABASE gamezone;

USE gamezone;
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
                          estado VARCHAR(30) NOT NULL,
                          tipo_arriendo VARCHAR(30) NOT NULL,
                          modelo_equipo VARCHAR(60) NOT NULL,
                          controles_extra INT,
                          incluye_juegos_extra BOOLEAN,
                          valor_total INT NOT NULL,
                          cliente_rut VARCHAR(12) NOT NULL,
                          FOREIGN KEY (cliente_rut) REFERENCES cliente(rut)
);




