
-- =========================================
-- V6: NUEVOS AEROPUERTOS Y RUTAS
-- =========================================

-- 1. NUEVOS AEROPUERTOS

INSERT INTO Aeropuerto
(codigo_IATA, nombre, ciudad, pais, husoHorario)
VALUES
('LET', 'Aeropuerto Internacional Alfredo Vasquez Cobo', 'Leticia', 'Colombia', 'America/Bogota'),
('BAQ', 'Aeropuerto Internacional Ernesto Cortissoz', 'Barranquilla', 'Colombia', 'America/Bogota'),
('BGA', 'Aeropuerto Internacional Palonegro', 'Bucaramanga', 'Colombia', 'America/Bogota'),
('SMR', 'Aeropuerto Internacional Simon Bolivar', 'Santa Marta', 'Colombia', 'America/Bogota'),
('PEI', 'Aeropuerto Internacional Matecana', 'Pereira', 'Colombia', 'America/Bogota'),
('ADZ', 'Aeropuerto Gustavo Rojas Pinilla', 'San Andres', 'Colombia', 'America/Bogota');

-- 2. TERMINALES

INSERT INTO Terminal (idTerminal, nombre, aeropuerto)
VALUES
(7, 'Terminal Leticia', 'LET'),
(8, 'Terminal Barranquilla', 'BAQ'),
(9, 'Terminal Bucaramanga', 'BGA'),
(10, 'Terminal Santa Marta', 'SMR'),
(11, 'Terminal Pereira', 'PEI'),
(12, 'Terminal San Andres', 'ADZ');

-- 3. PUERTAS

INSERT INTO Puerta (idPuerta, nombre, ubicacion, terminal)
VALUES
(13, 'Puerta LET-1', 'Norte', 7),
(14, 'Puerta LET-2', 'Sur', 7),
(15, 'Puerta BAQ-1', 'Norte', 8),
(16, 'Puerta BAQ-2', 'Sur', 8),
(17, 'Puerta BGA-1', 'Norte', 9),
(18, 'Puerta BGA-2', 'Sur', 9),
(19, 'Puerta SMR-1', 'Norte', 10),
(20, 'Puerta SMR-2', 'Sur', 10),
(21, 'Puerta PEI-1', 'Norte', 11),
(22, 'Puerta PEI-2', 'Sur', 11),
(23, 'Puerta ADZ-1', 'Norte', 12),
(24, 'Puerta ADZ-2', 'Sur', 12);

-- 5. NUEVAS RUTAS ENTRE LOS AEROPUERTOS

INSERT INTO Ruta
(numeroRuta, salidaPlaneada, llegadaPlaneada,
 aeropuertaSalida, aeropuertaLlegada)
VALUES
('CO001', '06:00:00', '08:00:00', 'BOG', 'LET'),
('CO002', '10:00:00', '12:00:00', 'LET', 'MDE'),
('CO003', '14:00:00', '16:00:00', 'MDE', 'LET'),
('CO004', '07:00:00', '08:00:00', 'BOG', 'BAQ'),
('CO005', '10:00:00', '11:00:00', 'BAQ', 'CTG'),
('CO006', '15:00:00', '16:00:00', 'CTG', 'BAQ'),
('CO007', '08:00:00', '09:00:00', 'CLO', 'BGA'),
('CO008', '12:00:00', '13:00:00', 'BGA', 'MDE'),
('CO009', '09:00:00', '10:30:00', 'BOG', 'SMR'),
('CO010', '13:00:00', '14:00:00', 'SMR', 'CTG'),
('CO011', '06:00:00', '07:00:00', 'PEI', 'BOG'),
('CO012', '11:00:00', '12:00:00', 'MDE', 'PEI'),
('CO013', '08:00:00', '10:00:00', 'BOG', 'ADZ'),
('CO014', '13:00:00', '14:00:00', 'ADZ', 'CTG'),
('CO015', '07:00:00', '08:00:00', 'BAQ', 'SMR'),
('CO016', '09:00:00', '10:00:00', 'BGA', 'PEI'),
('CO017', '15:00:00', '16:00:00', 'CLO', 'PEI'),
('CO018', '17:00:00', '18:30:00', 'SMR', 'BOG');

-- 6. GENERAR VUELOS PARA TODAS LAS RUTAS
CALL generar_vuelos();
