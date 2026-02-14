-- Creación de base de datos y uso
CREATE DATABASE IF NOT EXISTS citas_medicas_db;

ALTER DATABASE citas_medicas_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;

USE citas_medicas_db;

-- Tabla: especialidades
CREATE TABLE especialidades (
    id_especialidad INT AUTO_INCREMENT PRIMARY KEY,
    nombre_especialidad VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: hospitales
CREATE TABLE hospitales (
    id_hospital INT AUTO_INCREMENT PRIMARY KEY,
    nombre_hospital VARCHAR(100) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    ciudad VARCHAR(50),
    estado VARCHAR(50),
    pais VARCHAR(50) DEFAULT 'Colombia',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: medicos
CREATE TABLE medicos (
    id_medico INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    cedula_profesional VARCHAR(50) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: pacientes
CREATE TABLE pacientes (
    id_paciente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    direccion VARCHAR(255),
    genero ENUM('masculino', 'femenino', 'otro') DEFAULT 'otro',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: citas
CREATE TABLE citas (
    id_cita INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    id_medico INT NOT NULL,
    id_hospital INT NOT NULL,
    id_especialidad INT NOT NULL,
    fecha_hora DATETIME NOT NULL,
    duracion_minutos INT DEFAULT 30,
    estado ENUM('pendiente', 'confirmada', 'cancelada', 'completada', 'no_asistio') DEFAULT 'pendiente',
    motivo VARCHAR(255) NOT NULL,
    notas TEXT,
    costo DECIMAL(10,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente) ON DELETE CASCADE,
    FOREIGN KEY (id_medico) REFERENCES medicos(id_medico) ON DELETE CASCADE,
    FOREIGN KEY (id_hospital) REFERENCES hospitales(id_hospital) ON DELETE CASCADE,
    FOREIGN KEY (id_especialidad) REFERENCES especialidades(id_especialidad) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: seguros_medicos
CREATE TABLE seguros_medicos (
    id_seguro INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    nombre_seguro VARCHAR(100) NOT NULL,
    numero_poliza VARCHAR(50) NOT NULL,
    vigencia_desde DATE NOT NULL,
    vigencia_hasta DATE NOT NULL,
    cobertura TEXT,
    activo BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_paciente) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: historial_citas
CREATE TABLE historial_citas (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_cita INT NOT NULL,
    estado_anterior ENUM('pendiente', 'confirmada', 'cancelada', 'completada', 'no_asistio'),
    estado_nuevo ENUM('pendiente', 'confirmada', 'cancelada', 'completada', 'no_asistio'),
    notas_cambio TEXT,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_cita) REFERENCES citas(id_cita) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla Pivot: medico_especialidad
CREATE TABLE medico_especialidad (
    id_medico INT NOT NULL,
    id_especialidad INT NOT NULL,
    principal BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_medico, id_especialidad),
    FOREIGN KEY (id_medico) REFERENCES medicos(id_medico) ON DELETE CASCADE,
    FOREIGN KEY (id_especialidad) REFERENCES especialidades(id_especialidad) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla Pivot: medico_hospital
CREATE TABLE medico_hospital (
    id_medico INT NOT NULL,
    id_hospital INT NOT NULL,
    dia_semana ENUM('lunes', 'martes', 'miercoles', 'jueves', 'viernes', 'sabado', 'domingo') NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    consultorio VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_medico, id_hospital, dia_semana, hora_inicio),
    FOREIGN KEY (id_medico) REFERENCES medicos(id_medico) ON DELETE CASCADE,
    FOREIGN KEY (id_hospital) REFERENCES hospitales(id_hospital) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Índices para optimización
CREATE UNIQUE INDEX idx_unique_cita_medico_hora ON citas(id_medico, fecha_hora);
CREATE INDEX idx_citas_fecha ON citas(fecha_hora);
CREATE INDEX idx_citas_paciente ON citas(id_paciente);
CREATE INDEX idx_citas_estado ON citas(estado);
CREATE INDEX idx_pacientes_email ON pacientes(email);
CREATE INDEX idx_medicos_nombre ON medicos(nombre, apellido);
CREATE INDEX idx_seguros_paciente_activo ON seguros_medicos(id_paciente, activo);
CREATE INDEX idx_historial_cita_fecha ON historial_citas(id_cita, fecha_modificacion);

-- Trigger para auditoría de cambios en citas
DELIMITER $$

CREATE TRIGGER after_citas_insert
AFTER INSERT ON citas
FOR EACH ROW
BEGIN
    INSERT INTO historial_citas (id_cita, estado_anterior, estado_nuevo, notas_cambio)
    VALUES (NEW.id_cita, NULL, NEW.estado, 
            CONCAT('Cita creada con estado inicial: ', NEW.estado, 
                   '. Motivo: ', IFNULL(NEW.motivo, 'Sin motivo')));
END$$

CREATE TRIGGER after_citas_update
AFTER UPDATE ON citas
FOR EACH ROW
BEGIN
    IF OLD.estado != NEW.estado THEN
        INSERT INTO historial_citas (id_cita, estado_anterior, estado_nuevo, notas_cambio)
        VALUES (NEW.id_cita, OLD.estado, NEW.estado, 
                CONCAT('Cambio de estado: ', OLD.estado, ' -> ', NEW.estado, 
                       '. Notas: ', IFNULL(NEW.notas, 'Sin notas adicionales')));
    END IF;
END$$

CREATE TRIGGER before_citas_delete
BEFORE DELETE ON citas
FOR EACH ROW
BEGIN
    INSERT INTO historial_citas (id_cita, estado_anterior, estado_nuevo, notas_cambio)
    VALUES (OLD.id_cita, OLD.estado, 'cancelada',
            CONCAT('Cita eliminada del sistema. Último estado: ', OLD.estado,
                   '. Motivo: ', IFNULL(OLD.motivo, 'Sin motivo')));
END$$

DELIMITER ;

-- =====================================================
-- DATOS DE PRUEBA - CITAS MÉDICAS
-- =====================================================

-- Insertar especialidades médicas (10 registros)
INSERT INTO especialidades (id_especialidad, nombre_especialidad, descripcion) VALUES
(1, 'Medicina General', 'Atención primaria y consultas generales para diagnóstico y tratamiento de enfermedades comunes'),
(2, 'Cardiología', 'Diagnóstico y tratamiento de enfermedades del corazón y sistema cardiovascular'),
(3, 'Pediatría', 'Atención médica especializada para niños y adolescentes desde el nacimiento hasta los 18 años'),
(4, 'Ginecología y Obstetricia', 'Salud de la mujer, atención del embarazo, parto y enfermedades del sistema reproductor femenino'),
(5, 'Dermatología', 'Diagnóstico y tratamiento de enfermedades de la piel, cabello y uñas'),
(6, 'Oftalmología', 'Diagnóstico y tratamiento de problemas visuales y enfermedades del ojo'),
(7, 'Traumatología', 'Tratamiento de lesiones y enfermedades del sistema músculo-esquelético'),
(8, 'Neurología', 'Diagnóstico y tratamiento de trastornos del sistema nervioso'),
(9, 'Psiquiatría', 'Salud mental, diagnóstico y tratamiento de trastornos psiquiátricos'),
(10, 'Otorrinolaringología', 'Enfermedades del oído, nariz, garganta y estructuras relacionadas');

-- Insertar hospitales (4 hospitales en Bogotá)
INSERT INTO hospitales (id_hospital, nombre_hospital, direccion, telefono, email, ciudad, estado, pais) VALUES
(1, 'Hospital Universitario San Ignacio', 'Carrera 7 No. 40-62', '6015946161', 'contacto@sanignacio.gov.co', 'Bogotá', 'Cundinamarca', 'Colombia'),
(2, 'Clínica Shaio', 'Diagonal 115A No. 70C-30', '6016255555', 'info@shaio.com', 'Bogotá', 'Cundinamarca', 'Colombia'),
(3, 'Hospital Militar Central', 'Transversal 3A No. 49-00', '6013486969', 'contacto@hospitalmilitar.mil.co', 'Bogotá', 'Cundinamarca', 'Colombia'),
(4, 'Clínica Reina Sofía', 'Carrera 13 No. 65-35', '6015303030', 'info@reinasofia.com', 'Bogotá', 'Cundinamarca', 'Colombia');

-- Insertar médicos (16 médicos - 4 por hospital)
INSERT INTO medicos (id_medico, nombre, apellido, email, telefono, cedula_profesional) VALUES
-- Hospital San Ignacio
(1, 'Carlos', 'Rodríguez', 'carlos.rodriguez@sanignacio.gov.co', '6015946161', '12345678'),
(2, 'María', 'Fernández', 'maria.fernandez@sanignacio.gov.co', '6015946162', '23456789'),
(3, 'Andrés', 'Martínez', 'andres.martinez@sanignacio.gov.co', '6015946163', '34567890'),
(4, 'Laura', 'Sánchez', 'laura.sanchez@sanignacio.gov.co', '6015946164', '45678901'),
-- Clínica Shaio
(5, 'Roberto', 'Gómez', 'roberto.gomez@shaio.com', '6016255551', '56789012'),
(6, 'Patricia', 'Díaz', 'patricia.diaz@shaio.com', '6016255552', '67890123'),
(7, 'Fernando', 'López', 'fernando.lopez@shaio.com', '6016255553', '78901234'),
(8, 'Claudia', 'Herrera', 'claudia.herrera@shaio.com', '6016255554', '89012345'),
-- Hospital Militar Central
(9, 'Miguel', 'Torres', 'miguel.torres@militar.mil.co', '6013486961', '90123456'),
(10, 'Ana', 'Vargas', 'ana.vargas@militar.mil.co', '6013486962', '01234567'),
(11, 'Javier', 'Ramírez', 'javier.ramirez@militar.mil.co', '6013486963', '11223344'),
(12, 'Isabel', 'Castro', 'isabel.castro@militar.mil.co', '6013486964', '22334455'),
-- Clínica Reina Sofía
(13, 'Diego', 'Morales', 'diego.morales@reinasofia.com', '6015303031', '33445566'),
(14, 'Carolina', 'Ruiz', 'carolina.ruiz@reinasofia.com', '6015303032', '44556677'),
(15, 'Alejandro', 'Jiménez', 'alejandro.jimenez@reinasofia.com', '6015303033', '55667788'),
(16, 'Sofía', 'Mendoza', 'sofia.mendoza@reinasofia.com', '6015303034', '66778899');

-- Insertar pacientes (25 pacientes)
INSERT INTO pacientes (id_paciente, nombre, apellido, email, telefono, fecha_nacimiento, direccion, genero) VALUES
(1, 'Juan', 'Pérez', 'juan.perez@email.com', '3001234567', '1985-03-15', 'Calle 72 No. 10-34, Chapinero', 'masculino'),
(2, 'María', 'García', 'maria.garcia@email.com', '3012345678', '1990-07-22', 'Carrera 15 No. 85-12, Suba', 'femenino'),
(3, 'Pedro', 'López', 'pedro.lopez@email.com', '3023456789', '1978-11-08', 'Avenida Caracas No. 50-20, Teusaquillo', 'masculino'),
(4, 'Ana', 'Martínez', 'ana.martinez@email.com', '3034567890', '1995-02-14', 'Calle 100 No. 45-67, Usaquén', 'femenino'),
(5, 'Luis', 'González', 'luis.gonzalez@email.com', '3045678901', '1982-09-30', 'Carrera 30 No. 25-18, La Candelaria', 'masculino'),
(6, 'Carmen', 'Rodríguez', 'carmen.rodriguez@email.com', '3056789012', '1988-05-17', 'Calle 50 No. 15-40, Barrios Unidos', 'femenino'),
(7, 'José', 'Hernández', 'jose.hernandez@email.com', '3067890123', '1975-12-03', 'Avenida Boyacá No. 60-25, Engativá', 'masculino'),
(8, 'Laura', 'Díaz', 'laura.diaz@email.com', '3078901234', '1992-04-25', 'Carrera 7 No. 120-50, Usaquén', 'femenino'),
(9, 'Miguel', 'Torres', 'miguel.torres.pac@email.com', '3089012345', '1980-08-11', 'Calle 85 No. 30-15, Chapinero', 'masculino'),
(10, 'Rosa', 'Flores', 'rosa.flores@email.com', '3090123456', '1998-01-28', 'Carrera 20 No. 70-35, Teusaquillo', 'femenino'),
(11, 'David', 'Ruiz', 'david.ruiz@email.com', '3101234567', '1970-06-19', 'Avenida 68 No. 45-20, Suba', 'masculino'),
(12, 'Elena', 'Gómez', 'elena.gomez@email.com', '3112345678', '1993-10-05', 'Calle 130 No. 15-80, Usaquén', 'femenino'),
(13, 'Andrés', 'Jiménez', 'andres.jimenez@email.com', '3123456789', '1986-03-23', 'Carrera 11 No. 95-40, Chapinero', 'masculino'),
(14, 'Patricia', 'Vargas', 'patricia.vargas@email.com', '3134567890', '1991-07-09', 'Calle 60 No. 5-25, La Candelaria', 'femenino'),
(15, 'Fernando', 'Castro', 'fernando.castro@email.com', '3145678901', '1977-11-27', 'Avenida NQS No. 80-15, Barrios Unidos', 'masculino'),
(16, 'Sandra', 'Moreno', 'sandra.moreno@email.com', '3156789012', '1996-02-02', 'Carrera 5 No. 110-60, Usaquén', 'femenino'),
(17, 'Ricardo', 'Muñoz', 'ricardo.munoz@email.com', '3167890123', '1983-09-14', 'Calle 45 No. 20-35, Teusaquillo', 'masculino'),
(18, 'Claudia', 'Ríos', 'claudia.rios@email.com', '3178901234', '1989-05-31', 'Avenida Suba No. 90-45, Suba', 'femenino'),
(19, 'Carlos', 'Herrera', 'carlos.herrera.pac@email.com', '3189012345', '1974-12-18', 'Carrera 25 No. 55-10, Barrios Unidos', 'masculino'),
(20, 'Martha', 'Suárez', 'martha.suarez@email.com', '3190123456', '1994-08-07', 'Calle 110 No. 8-75, Usaquén', 'femenino'),
(21, 'Jaime', 'Navarro', 'jaime.navarro@email.com', '3201234567', '1981-04-22', 'Avenida Caracas No. 70-30, Chapinero', 'masculino'),
(22, 'Lucía', 'Molina', 'lucia.molina@email.com', '3212345678', '1997-01-10', 'Carrera 18 No. 78-55, Engativá', 'femenino'),
(23, 'Oscar', 'Ortega', 'oscar.ortega@email.com', '3223456789', '1976-10-29', 'Calle 35 No. 40-20, La Candelaria', 'masculino'),
(24, 'Diana', 'Vega', 'diana.vega@email.com', '3234567890', '1990-06-15', 'Avenida 19 No. 100-15, Usaquén', 'femenino'),
(25, 'Pablo', 'Acosta', 'pablo.acosta@email.com', '3245678901', '1984-03-08', 'Carrera 9 No. 65-30, Chapinero', 'masculino');

-- Insertar relación médico-especialidad
INSERT INTO medico_especialidad (id_medico, id_especialidad, principal) VALUES
-- Hospital San Ignacio
(1, 1, true),  -- Carlos Rodríguez - Medicina General
(2, 2, true),  -- María Fernández - Cardiología
(2, 1, false), -- María Fernández - Medicina General (secundaria)
(3, 3, true),  -- Andrés Martínez - Pediatría
(4, 4, true),  -- Laura Sánchez - Ginecología
-- Clínica Shaio
(5, 7, true),  -- Roberto Gómez - Traumatología
(5, 1, false), -- Roberto Gómez - Medicina General (secundaria)
(6, 5, true),  -- Patricia Díaz - Dermatología
(7, 6, true),  -- Fernando López - Oftalmología
(8, 8, true),  -- Claudia Herrera - Neurología
-- Hospital Militar Central
(9, 2, true),  -- Miguel Torres - Cardiología
(10, 3, true), -- Ana Vargas - Pediatría
(10, 1, false),-- Ana Vargas - Medicina General (secundaria)
(11, 9, true), -- Javier Ramírez - Psiquiatría
(12, 10, true),-- Isabel Castro - Otorrinolaringología
-- Clínica Reina Sofía
(13, 1, true), -- Diego Morales - Medicina General
(13, 7, false),-- Diego Morales - Traumatología (secundaria)
(14, 4, true), -- Carolina Ruiz - Ginecología
(15, 5, true), -- Alejandro Jiménez - Dermatología
(16, 6, true); -- Sofía Mendoza - Oftalmología

-- Insertar relación médico-hospital con horarios
INSERT INTO medico_hospital (id_medico, id_hospital, dia_semana, hora_inicio, hora_fin, consultorio) VALUES
-- Hospital San Ignacio (médicos 1-4)
(1, 1, 'lunes', '08:00:00', '12:00:00', '101'),
(1, 1, 'miercoles', '08:00:00', '12:00:00', '101'),
(1, 1, 'viernes', '14:00:00', '18:00:00', '101'),
(2, 1, 'lunes', '14:00:00', '18:00:00', '205'),
(2, 1, 'martes', '08:00:00', '12:00:00', '205'),
(2, 1, 'jueves', '08:00:00', '12:00:00', '205'),
(3, 1, 'martes', '14:00:00', '18:00:00', '310'),
(3, 1, 'jueves', '14:00:00', '18:00:00', '310'),
(3, 1, 'sabado', '08:00:00', '13:00:00', '310'),
(4, 1, 'lunes', '08:00:00', '12:00:00', '415'),
(4, 1, 'miercoles', '14:00:00', '18:00:00', '415'),
(4, 1, 'viernes', '08:00:00', '12:00:00', '415'),
-- Clínica Shaio (médicos 5-8)
(5, 2, 'lunes', '08:00:00', '12:00:00', 'A-101'),
(5, 2, 'miercoles', '08:00:00', '12:00:00', 'A-101'),
(5, 2, 'viernes', '08:00:00', '12:00:00', 'A-101'),
(6, 2, 'martes', '08:00:00', '12:00:00', 'B-205'),
(6, 2, 'jueves', '08:00:00', '12:00:00', 'B-205'),
(6, 2, 'sabado', '08:00:00', '13:00:00', 'B-205'),
(7, 2, 'lunes', '14:00:00', '18:00:00', 'C-310'),
(7, 2, 'miercoles', '14:00:00', '18:00:00', 'C-310'),
(7, 2, 'viernes', '14:00:00', '18:00:00', 'C-310'),
(8, 2, 'martes', '14:00:00', '18:00:00', 'D-415'),
(8, 2, 'jueves', '14:00:00', '18:00:00', 'D-415'),
-- Hospital Militar Central (médicos 9-12)
(9, 3, 'lunes', '08:00:00', '12:00:00', 'M-101'),
(9, 3, 'martes', '08:00:00', '12:00:00', 'M-101'),
(9, 3, 'jueves', '14:00:00', '18:00:00', 'M-101'),
(10, 3, 'lunes', '14:00:00', '18:00:00', 'M-205'),
(10, 3, 'miercoles', '08:00:00', '12:00:00', 'M-205'),
(10, 3, 'viernes', '08:00:00', '12:00:00', 'M-205'),
(11, 3, 'martes', '14:00:00', '18:00:00', 'M-310'),
(11, 3, 'jueves', '08:00:00', '12:00:00', 'M-310'),
(11, 3, 'sabado', '08:00:00', '13:00:00', 'M-310'),
(12, 3, 'lunes', '08:00:00', '12:00:00', 'M-415'),
(12, 3, 'miercoles', '14:00:00', '18:00:00', 'M-415'),
(12, 3, 'viernes', '14:00:00', '18:00:00', 'M-415'),
-- Clínica Reina Sofía (médicos 13-16)
(13, 4, 'lunes', '08:00:00', '12:00:00', 'RS-101'),
(13, 4, 'miercoles', '08:00:00', '12:00:00', 'RS-101'),
(13, 4, 'viernes', '08:00:00', '12:00:00', 'RS-101'),
(14, 4, 'martes', '08:00:00', '12:00:00', 'RS-205'),
(14, 4, 'jueves', '08:00:00', '12:00:00', 'RS-205'),
(14, 4, 'sabado', '08:00:00', '13:00:00', 'RS-205'),
(15, 4, 'lunes', '14:00:00', '18:00:00', 'RS-310'),
(15, 4, 'miercoles', '14:00:00', '18:00:00', 'RS-310'),
(15, 4, 'viernes', '14:00:00', '18:00:00', 'RS-310'),
(16, 4, 'martes', '14:00:00', '18:00:00', 'RS-415'),
(16, 4, 'jueves', '14:00:00', '18:00:00', 'RS-415');

-- Insertar seguros médicos (10 pacientes con seguro)
INSERT INTO seguros_medicos (id_seguro, id_paciente, nombre_seguro, numero_poliza, vigencia_desde, vigencia_hasta, cobertura, activo) VALUES
(1, 1, 'EPS Sanitas', 'SAN123456', '2025-01-01', '2026-12-31', 'Plan integral de salud, consultas, medicamentos, hospitalización', true),
(2, 3, 'EPS Sura', 'SUR789012', '2025-06-01', '2026-05-31', 'Cobertura básica, consultas generales, urgencias', true),
(3, 5, 'EPS Coomeva', 'COO345678', '2025-03-01', '2026-02-28', 'Plan familiar, consultas, exámenes de diagnóstico', true),
(4, 7, 'EPS Salud Total', 'STT901234', '2025-01-01', '2026-12-31', 'Cobertura total, consultas especializadas, cirugías', true),
(5, 9, 'EPS Sanitas', 'SAN567890', '2025-07-01', '2026-06-30', 'Plan premium, consultas, medicamentos especializados', true),
(6, 11, 'EPS Sura', 'SUR234567', '2025-04-01', '2026-03-31', 'Cobertura empresarial, consultas, exámenes', true),
(7, 13, 'EPS Coomeva', 'COO890123', '2025-02-01', '2026-01-31', 'Plan básico, consultas generales', true),
(8, 15, 'EPS Salud Total', 'STT456789', '2025-08-01', '2026-07-31', 'Cobertura integral, consultas, hospitalización', true),
(9, 17, 'EPS Sanitas', 'SAN678901', '2025-05-01', '2026-04-30', 'Plan familiar extendido, consultas, medicamentos', true),
(10, 19, 'EPS Sura', 'SUR012345', '2025-09-01', '2026-08-31', 'Cobertura básica, consultas, urgencias', true);

-- Insertar citas (30 citas con fechas futuras feb-mar 2026)
-- Fechas verificadas contra horarios de medico_hospital para cada médico
INSERT INTO citas (id_cita, id_paciente, id_medico, id_hospital, id_especialidad, fecha_hora, duracion_minutos, estado, motivo, notas, costo) VALUES
-- Febrero 2026
(1, 1, 1, 1, 1, '2026-02-16 09:00:00', 30, 'confirmada', 'Consulta general por dolor de cabeza persistente', 'Paciente con antecedentes de migraña', 50000.00),
(2, 2, 4, 1, 4, '2026-02-16 10:00:00', 30, 'confirmada', 'Control prenatal - semana 20', 'Embarazo sin complicaciones', 80000.00),
(3, 3, 5, 2, 7, '2026-02-18 09:00:00', 30, 'pendiente', 'Dolor en rodilla derecha después de ejercicio', 'Paciente deportista', 70000.00),
(4, 4, 6, 2, 5, '2026-02-17 10:00:00', 30, 'confirmada', 'Revisión de lunares en espalda', 'Control anual de dermatología', 60000.00),
(5, 5, 9, 3, 2, '2026-02-17 09:00:00', 30, 'pendiente', 'Control de hipertensión arterial', 'Paciente con tratamiento crónico', 90000.00),
(6, 6, 10, 3, 3, '2026-02-18 10:00:00', 30, 'confirmada', 'Consulta pediátrica - niño de 5 años', 'Control de crecimiento y desarrollo', 50000.00),
(7, 7, 13, 4, 1, '2026-02-18 09:00:00', 30, 'pendiente', 'Consulta general por fatiga', 'Paciente requiere exámenes de sangre', 50000.00),
(8, 8, 14, 4, 4, '2026-02-19 10:00:00', 30, 'confirmada', 'Control ginecológico anual', 'Papanicolau y examen de mama', 80000.00),
(9, 9, 2, 1, 2, '2026-02-19 09:00:00', 30, 'pendiente', 'Dolor en el pecho ocasional', 'Requiere electrocardiograma', 100000.00),
(10, 10, 3, 1, 3, '2026-02-19 15:00:00', 30, 'confirmada', 'Consulta por fiebre en niño de 8 años', 'Posible infección viral', 50000.00),
(11, 11, 7, 2, 6, '2026-02-20 15:00:00', 30, 'pendiente', 'Dificultad para ver de cerca', 'Posible presbicia', 70000.00),
(12, 12, 8, 2, 8, '2026-02-19 15:00:00', 30, 'confirmada', 'Consultas por dolores de cabeza frecuentes', 'Posible migraña crónica', 90000.00),
(13, 13, 11, 3, 9, '2026-02-24 15:00:00', 45, 'pendiente', 'Primera consulta psiquiatría - ansiedad', 'Evaluación inicial', 120000.00),
(14, 14, 12, 3, 10, '2026-02-23 10:00:00', 30, 'confirmada', 'Dolor de oído persistente', 'Posible otitis media', 60000.00),
(15, 15, 15, 4, 5, '2026-02-25 15:00:00', 30, 'pendiente', 'Erupción cutánea en brazos', 'Posible dermatitis alérgica', 60000.00),
-- Marzo 2026
(16, 16, 16, 4, 6, '2026-03-03 15:00:00', 30, 'confirmada', 'Control de miopía', 'Cambio de lentes de contacto', 70000.00),
(17, 17, 1, 1, 1, '2026-03-02 09:00:00', 30, 'pendiente', 'Consulta general - tos persistente', 'Más de 3 semanas con tos', 50000.00),
(18, 18, 4, 1, 4, '2026-03-02 09:00:00', 30, 'confirmada', 'Control prenatal - semana 24', 'Embarazo controlado', 80000.00),
(19, 19, 5, 2, 7, '2026-03-04 09:00:00', 30, 'pendiente', 'Dolor lumbar crónico', 'Requiere evaluación de columna', 70000.00),
(20, 20, 6, 2, 5, '2026-03-05 09:00:00', 30, 'confirmada', 'Acné facial severo', 'Tratamiento dermatológico', 60000.00),
(21, 21, 9, 3, 2, '2026-03-03 09:00:00', 30, 'pendiente', 'Segunda opinión cardiológica', 'Arritmia detectada', 100000.00),
(22, 22, 10, 3, 3, '2026-03-04 09:00:00', 30, 'confirmada', 'Control pediátrico - bebé de 6 meses', 'Vacunación y control', 50000.00),
(23, 23, 13, 4, 1, '2026-03-04 09:00:00', 30, 'pendiente', 'Chequeo médico general', 'Examen laboral requerido', 50000.00),
(24, 24, 14, 4, 4, '2026-03-05 09:00:00', 30, 'confirmada', 'Consulta por irregularidades menstruales', 'Evaluación hormonal', 80000.00),
(25, 25, 2, 1, 2, '2026-03-09 15:00:00', 30, 'pendiente', 'Control cardiología - seguimiento', 'Paciente con arritmia controlada', 90000.00),
(26, 1, 3, 1, 3, '2026-03-10 15:00:00', 30, 'confirmada', 'Consulta pediátrica hijo de 10 años', 'Control anual', 50000.00),
(27, 3, 7, 2, 6, '2026-03-09 15:00:00', 30, 'pendiente', 'Cansancio visual por trabajo en computadora', 'Evaluación visual completa', 70000.00),
(28, 5, 11, 3, 9, '2026-03-10 15:00:00', 45, 'confirmada', 'Seguimiento tratamiento ansiedad', 'Control mensual', 120000.00),
(29, 7, 8, 2, 8, '2026-03-10 15:00:00', 30, 'pendiente', 'Hormigueo en manos', 'Posible síndrome del túnel carpiano', 90000.00),
(30, 9, 12, 3, 10, '2026-03-11 15:00:00', 30, 'confirmada', 'Problemas de sinusitis crónica', 'Evaluación para posible cirugía', 60000.00);

-- Fin del script de creación de la base de datos de citas médicas
