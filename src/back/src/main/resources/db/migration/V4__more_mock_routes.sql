
-- =========================================
-- V4: RUTAS ADICIONALES PARA EL BUSCADOR
-- =========================================

INSERT INTO Ruta
(numeroRuta, salidaPlaneada, llegadaPlaneada,
 aeropuertaSalida, aeropuertaLlegada)
VALUES

-- Rutas adicionales desde y hacia Bogota
('AN003', '11:00:00', '12:00:00', 'BOG', 'MDE'),
('AN004', '15:00:00', '16:00:00', 'BOG', 'MDE'),
('AN005', '13:00:00', '14:00:00', 'MDE', 'BOG'),

('SW003', '10:00:00', '11:00:00', 'BOG', 'CLO'),
('SW004', '16:00:00', '17:00:00', 'CLO', 'BOG'),

('AA003', '08:00:00', '09:30:00', 'BOG', 'CTG'),
('AA004', '19:00:00', '20:30:00', 'CTG', 'BOG'),

-- Rutas entre Medellin y Cali
('AN006', '07:00:00', '08:00:00', 'MDE', 'CLO'),
('AN007', '14:00:00', '15:00:00', 'MDE', 'CLO'),
('AN008', '09:00:00', '10:00:00', 'CLO', 'MDE'),

-- Rutas entre Medellin y Cartagena
('SW005', '08:00:00', '09:15:00', 'MDE', 'CTG'),
('SW006', '16:00:00', '17:15:00', 'CTG', 'MDE'),

-- Rutas entre Cali y Cartagena
('AA005', '06:00:00', '07:30:00', 'CLO', 'CTG'),
('AA006', '12:00:00', '13:30:00', 'CTG', 'CLO'),

-- Rutas adicionales
('AN009', '18:00:00', '19:00:00', 'MDE', 'BOG'),
('SW007', '18:00:00', '19:00:00', 'BOG', 'CLO'),
('AA007', '10:00:00', '11:30:00', 'BOG', 'CTG'),
('AN010', '20:00:00', '21:00:00', 'CLO', 'BOG');
