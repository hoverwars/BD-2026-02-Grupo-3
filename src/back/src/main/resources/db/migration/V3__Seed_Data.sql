
-- Seed data: initial companies, airports, routes,
-- aircraft, pilots and flight personnel.

-- =========================================
-- 1. COMPANIAS
-- =========================================

INSERT INTO Compania (idCompania, nombre, fechaCreacion) VALUES
(1, 'AeroNova', '2005-03-15'),
(2, 'SkyWings', '2010-07-20'),
(3, 'AndesAir', '2018-01-10');

-- =========================================
-- 2. MODELOS DE AVION
-- =========================================

INSERT INTO ModeloAvion
(idModeloAvion, nombre, capacidad, autonomiaPlaneada, marca)
VALUES
(1, 'A320', 180, 6100, 'Airbus'),
(2, 'A350', 300, 15000, 'Airbus'),
(3, 'B737', 189, 5600, 'Boeing'),
(4, 'B787', 290, 13620, 'Boeing');

-- =========================================
-- 3. AEROPUERTOS
-- =========================================

INSERT INTO Aeropuerto
(codigo_IATA, nombre, ciudad, pais, husoHorario)
VALUES
('BOG', 'Aeropuerto El Dorado', 'Bogota', 'Colombia', 'America/Bogota'),
('MDE', 'Aeropuerto Jose Maria Cordova', 'Medellin', 'Colombia', 'America/Bogota'),
('CLO', 'Aeropuerto Alfonso Bonilla Aragon', 'Cali', 'Colombia', 'America/Bogota'),
('CTG', 'Aeropuerto Rafael Nunez', 'Cartagena', 'Colombia', 'America/Bogota');

-- =========================================
-- 4. TERMINALES
-- =========================================

INSERT INTO Terminal (idTerminal, nombre, aeropuerto) VALUES
(1, 'Terminal 1 Bogota', 'BOG'),
(2, 'Terminal 2 Bogota', 'BOG'),
(3, 'Terminal Principal Medellin', 'MDE'),
(4, 'Terminal Principal Cali', 'CLO'),
(5, 'Terminal Principal Cartagena', 'CTG'),
(6, 'Terminal Nacional Medellin', 'MDE');

-- =========================================
-- 5. PUERTAS
-- =========================================

INSERT INTO Puerta (idPuerta, nombre, ubicacion, terminal) VALUES
(1, 'A01', 'Zona norte', 1),
(2, 'A02', 'Zona sur', 1),
(3, 'B01', 'Zona internacional', 2),
(4, 'B02', 'Zona nacional', 2),
(5, 'C01', 'Zona norte', 3),
(6, 'C02', 'Zona sur', 3),
(7, 'D01', 'Zona principal', 4),
(8, 'D02', 'Zona secundaria', 4),
(9, 'E01', 'Zona norte', 5),
(10, 'E02', 'Zona sur', 5),
(11, 'F01', 'Zona principal', 6),
(12, 'F02', 'Zona secundaria', 6);

-- =========================================
-- 6. RUTAS
-- =========================================

INSERT INTO Ruta
(numeroRuta, salidaPlaneada, llegadaPlaneada,
 aeropuertaSalida, aeropuertaLlegada)
VALUES
('AN001', '06:00:00', '07:00:00', 'BOG', 'MDE'),
('AN002', '09:00:00', '10:00:00', 'MDE', 'BOG'),
('SW001', '08:00:00', '09:00:00', 'BOG', 'CLO'),
('SW002', '12:00:00', '13:00:00', 'CLO', 'BOG'),
('AA001', '14:00:00', '15:30:00', 'BOG', 'CTG'),
('AA002', '17:00:00', '18:30:00', 'CTG', 'BOG');

-- =========================================
-- 7. PILOTOS
-- =========================================

INSERT INTO Piloto
(idPiloto, diploma, fechaLicencia, compania)
VALUES
(101, 'LIC-PIL-001', '2015-03-10', 1),
(102, 'LIC-PIL-002', '2017-06-15', 1),
(103, 'LIC-PIL-003', '2016-09-20', 2),
(104, 'LIC-PIL-004', '2019-02-11', 2),
(105, 'LIC-PIL-005', '2018-05-25', 3),
(106, 'LIC-PIL-006', '2020-08-30', 3);

-- =========================================
-- 8. PERSONAL DE VUELO
-- =========================================

INSERT INTO PersonalVuelo
(idPersonalVuelo, puesto, compania)
VALUES
(201, 'Auxiliar de vuelo', 1),
(202, 'Jefe de cabina', 1),
(203, 'Auxiliar de vuelo', 1),
(204, 'Jefe de cabina', 2),
(205, 'Auxiliar de vuelo', 2),
(206, 'Auxiliar de vuelo', 3),
(207, 'Jefe de cabina', 3),
(208, 'Auxiliar de vuelo', 3);

-- =========================================
-- 9. PERSONAS
-- =========================================

INSERT INTO Persona
(idPersona, documento, nombres, apellidos,
 client, piloto, personalVuelo)
VALUES
(1, 'DOC1001', 'Carlos', 'Ramirez', NULL, 101, NULL),
(2, 'DOC1002', 'Laura', 'Gomez', NULL, 102, NULL),
(3, 'DOC1003', 'Andres', 'Martinez', NULL, 103, NULL),
(4, 'DOC1004', 'Sofia', 'Torres', NULL, 104, NULL),
(5, 'DOC1005', 'Daniel', 'Herrera', NULL, 105, NULL),
(6, 'DOC1006', 'Valentina', 'Castro', NULL, 106, NULL),
(7, 'DOC2001', 'Camila', 'Rodriguez', NULL, NULL, 201),
(8, 'DOC2002', 'Juan', 'Perez', NULL, NULL, 202),
(9, 'DOC2003', 'Maria', 'Lopez', NULL, NULL, 203),
(10, 'DOC2004', 'David', 'Moreno', NULL, NULL, 204),
(11, 'DOC2005', 'Isabella', 'Rojas', NULL, NULL, 205),
(12, 'DOC2006', 'Mateo', 'Diaz', NULL, NULL, 206),
(13, 'DOC2007', 'Daniela', 'Vargas', NULL, NULL, 207),
(14, 'DOC2008', 'Samuel', 'Ortiz', NULL, NULL, 208);

-- =========================================
-- 10. AVIONES
-- =========================================

INSERT INTO Avion
(numAvion, fechaFabricacion, modelo, compania)
VALUES
(301, '2018-04-12', 1, 1),
(302, '2020-08-20', 2, 1),
(303, '2019-02-15', 3, 2),
(304, '2021-06-10', 4, 2),
(305, '2022-01-25', 1, 3),
(306, '2023-03-18', 3, 3);

-- =========================================
-- 11. REVISIONES
-- =========================================

INSERT INTO Revision
(idRevision, tipo, resultado, fecha, comentiaros, avion)
VALUES
(1, 'Preventiva', 'Aprobada', '2025-01-10', 'Revision general sin novedades', 301),
(2, 'Tecnica', 'Aprobada', '2025-02-15', 'Sistemas de navegacion revisados', 302),
(3, 'Preventiva', 'Aprobada', '2025-03-20', 'Mantenimiento de motores completado', 303),
(4, 'Correctiva', 'Aprobada', '2025-04-12', 'Sistema electrico reparado', 304),
(5, 'Preventiva', 'Aprobada', '2025-05-18', 'Revision estructural completada', 305),
(6, 'Tecnica', 'Aprobada', '2025-06-22', 'Instrumentos de cabina revisados', 306),
(7, 'Preventiva', 'Aprobada', '2025-07-05', 'Inspeccion de tren de aterrizaje', 301),
(8, 'Tecnica', 'Aprobada', '2025-08-14', 'Sistemas hidraulicos revisados', 303);
