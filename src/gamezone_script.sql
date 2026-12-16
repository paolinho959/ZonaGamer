CREATE DATABASE zonagamer;

USE zonagamer;

CREATE TABLE arriendo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(4) NOT NULL UNIQUE,
    fecha_arriendo DATE NOT NULL,
    dias_arriendo INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    tipo_arriendo VARCHAR(30) NOT NULL,
    valor_total INT NOT NULL,
    cliente_rut VARCHAR(10) NOT NULL
);




