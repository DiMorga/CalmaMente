DROP DATABASE IF EXISTS calmamente;
CREATE DATABASE calmamente CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE calmamente;
CREATE TABLE solicitante (
    id INT NOT NULL AUTO_INCREMENT,
    nombre_completo VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    CONSTRAINT pk_solicitante PRIMARY KEY (id),
    CONSTRAINT uq_solicitante_correo UNIQUE (correo)
);
CREATE TABLE proceso_atencion (
    codigo VARCHAR(7) NOT NULL,
    id_solicitante INT NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    enfoque VARCHAR(150) NOT NULL,
    sesiones_previstas INT NOT NULL,
    tarifa_base INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    modalidad VARCHAR(15) NULL,
    frecuencia_dias INT NULL,
    cupo_maximo INT NULL,
    tipo_material VARCHAR(15) NULL,
    CONSTRAINT pk_proceso_atencion PRIMARY KEY (codigo),
    CONSTRAINT fk_proceso_solicitante FOREIGN KEY (id_solicitante) REFERENCES solicitante (id),
    CONSTRAINT ck_proceso_sesiones CHECK (sesiones_previstas BETWEEN 1 AND 40),
    CONSTRAINT ck_proceso_tarifa CHECK (tarifa_base BETWEEN 5000 AND 100000),
    CONSTRAINT ck_proceso_estado CHECK (estado IN ('Solicitado', 'En orientación', 'En seguimiento', 'Cerrado'))
);
INSERT INTO solicitante (nombre_completo, correo, telefono) VALUES
('Camila Ríos Soto', 'camila.rios@ejemplo.cl', '912345678'),
('Matías Vega Muñoz', 'matias.vega@ejemplo.cl', '987654321'),
('Valentina Pardo Rojas', 'valentina.pardo@ejemplo.cl', '956781234');
