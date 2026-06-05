-- ============================================================
--  SISTEMA DE GESTIÓN DE TURNOS MÉDICOS - Base de datos MySQL
-- ============================================================

DROP DATABASE IF EXISTS clinica;
CREATE DATABASE clinica;
USE clinica;

-- Tabla: especialidad
CREATE TABLE especialidad (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

-- Tabla: paciente
CREATE TABLE paciente (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL,
    dni      VARCHAR(20)  NOT NULL UNIQUE,
    telefono VARCHAR(30)
);

-- Tabla: medico  (FK -> especialidad)
CREATE TABLE medico (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    matricula       VARCHAR(50)  NOT NULL UNIQUE,
    especialidad_id INT NOT NULL,
    FOREIGN KEY (especialidad_id) REFERENCES especialidad(id)
);

-- Tabla: turno  (FK -> paciente y FK -> medico)
CREATE TABLE turno (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    paciente_id INT NOT NULL,
    medico_id   INT NOT NULL,
    fecha       DATETIME NOT NULL,
    estado      VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADO',
    FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    FOREIGN KEY (medico_id)   REFERENCES medico(id)
);

-- Datos iniciales: especialidades
INSERT INTO especialidad (nombre) VALUES
    ('Cardiología'),
    ('Pediatría'),
    ('Clínica Médica');
