-- Indexes for flight search by origin, destination,
-- date, status and maximum price.

CREATE INDEX idx_ruta_origen_destino
    ON Ruta (aeropuertaSalida, aeropuertaLlegada);

CREATE INDEX idx_vuelo_fecha_estado_precio
    ON Vuelo (fecha, estado, precio);

-- Flight generation: one flight per route and per day, from today to today + 3 months.

-- =========================================
-- 1. SCHEMA
-- =========================================

-- idVuelo is referenced by foreign keys, which blocks MODIFY while checks are enabled.
SET FOREIGN_KEY_CHECKS = 0;
ALTER TABLE Vuelo MODIFY idVuelo INT NOT NULL AUTO_INCREMENT;
SET FOREIGN_KEY_CHECKS = 1;

ALTER TABLE Vuelo ADD CONSTRAINT uq_Vuelo_ruta_fecha UNIQUE (ruta, fecha);

-- =========================================
-- 2. MORE FLIGHT PERSONNEL
-- =========================================

-- A flight takes 1 'Jefe de cabina' and 4 'Auxiliar de vuelo' of its company.

INSERT INTO PersonalVuelo (idPersonalVuelo, puesto, compania) VALUES
(209, 'Jefe de cabina', 1),
(210, 'Auxiliar de vuelo', 1),
(211, 'Auxiliar de vuelo', 1),
(212, 'Auxiliar de vuelo', 1),
(213, 'Auxiliar de vuelo', 1),
(214, 'Jefe de cabina', 2),
(215, 'Auxiliar de vuelo', 2),
(216, 'Auxiliar de vuelo', 2),
(217, 'Auxiliar de vuelo', 2),
(218, 'Auxiliar de vuelo', 2),
(219, 'Auxiliar de vuelo', 2),
(220, 'Jefe de cabina', 3),
(221, 'Auxiliar de vuelo', 3),
(222, 'Auxiliar de vuelo', 3),
(223, 'Auxiliar de vuelo', 3),
(224, 'Auxiliar de vuelo', 3);

INSERT INTO Persona (documento, nombres, apellidos, personalVuelo) VALUES
('DOC2009', 'Paula', 'Mendoza', 209),
('DOC2010', 'Santiago', 'Guerrero', 210),
('DOC2011', 'Natalia', 'Cardenas', 211),
('DOC2012', 'Sebastian', 'Rios', 212),
('DOC2013', 'Gabriela', 'Salazar', 213),
('DOC2014', 'Nicolas', 'Mejia', 214),
('DOC2015', 'Mariana', 'Ospina', 215),
('DOC2016', 'Felipe', 'Arango', 216),
('DOC2017', 'Juliana', 'Restrepo', 217),
('DOC2018', 'Alejandro', 'Quintero', 218),
('DOC2019', 'Sara', 'Montoya', 219),
('DOC2020', 'Tomas', 'Zuluaga', 220),
('DOC2021', 'Ana', 'Cifuentes', 221),
('DOC2022', 'Julian', 'Bedoya', 222),
('DOC2023', 'Lucia', 'Pardo', 223),
('DOC2024', 'Emilio', 'Suarez', 224);

-- =========================================
-- 3. GENERATION PROCEDURE
-- =========================================

DELIMITER $$

-- Creates the missing (route, date) flights of the window; does nothing when none is missing.
-- Company, gates, aircraft and crew are picked at random; availability is not checked.
CREATE PROCEDURE generar_vuelos()
BEGIN
  DECLARE v_fecha DATE DEFAULT CURRENT_DATE;
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    RESIGNAL;
  END;

  START TRANSACTION;

  WHILE v_fecha <= CURRENT_DATE + INTERVAL 3 MONTH DO
    BEGIN
      DECLARE v_fin BOOLEAN DEFAULT FALSE;
      DECLARE v_ruta VARCHAR(20);
      DECLARE v_salida, v_llegada TIME;
      DECLARE v_origen, v_destino VARCHAR(3);
      DECLARE v_compania, v_avion, v_piloto, v_copiloto INT;
      DECLARE v_puerta_salida, v_puerta_llegada INT;
      DECLARE v_vuelo INT;

      -- Routes that have no flight on this date yet
      DECLARE c_rutas CURSOR FOR
        SELECT numeroRuta, salidaPlaneada, llegadaPlaneada,
               aeropuertaSalida, aeropuertaLlegada
        FROM Ruta r
        WHERE NOT EXISTS (SELECT 1 FROM Vuelo v
                          WHERE v.ruta = r.numeroRuta AND v.fecha = v_fecha);
      DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fin = TRUE;

      OPEN c_rutas;
      bucle: LOOP
        FETCH c_rutas INTO v_ruta, v_salida, v_llegada, v_origen, v_destino;
        IF v_fin THEN
          LEAVE bucle;
        END IF;

        SET v_compania = (SELECT idCompania FROM Compania ORDER BY RAND() LIMIT 1);

        SET v_puerta_salida = (SELECT p.idPuerta FROM Puerta p
                               JOIN Terminal t ON t.idTerminal = p.terminal
                               WHERE t.aeropuerto = v_origen
                               ORDER BY RAND() LIMIT 1);
        SET v_puerta_llegada = (SELECT p.idPuerta FROM Puerta p
                                JOIN Terminal t ON t.idTerminal = p.terminal
                                WHERE t.aeropuerto = v_destino
                                ORDER BY RAND() LIMIT 1);

        SET v_avion = (SELECT numAvion FROM Avion
                       WHERE compania = v_compania
                       ORDER BY RAND() LIMIT 1);
        SET v_piloto = (SELECT idPiloto FROM Piloto
                        WHERE compania = v_compania
                        ORDER BY RAND() LIMIT 1);
        SET v_copiloto = (SELECT idPiloto FROM Piloto
                          WHERE compania = v_compania AND idPiloto <> v_piloto
                          ORDER BY RAND() LIMIT 1);

        -- precio is in COP, from 150 000 to 600 000, rounded to the thousand
        INSERT INTO Vuelo (estado, fecha, salidaReal, llegadaReal, precio, ruta,
                           puertaSalida, puertaLlegada, compania, avion,
                           piloto, copiloto)
        VALUES ('Programado', v_fecha, v_salida, v_llegada,
                ROUND(150000 + RAND() * 450000, -3), v_ruta,
                v_puerta_salida, v_puerta_llegada, v_compania, v_avion,
                v_piloto, v_copiloto);
        SET v_vuelo = LAST_INSERT_ID();

        INSERT INTO PersonalEnVuelo (personal, vuelo)
        (SELECT idPersonalVuelo, v_vuelo FROM PersonalVuelo
          WHERE compania = v_compania AND puesto = 'Jefe de cabina'
          ORDER BY RAND() LIMIT 1)
        UNION ALL
        (SELECT idPersonalVuelo, v_vuelo FROM PersonalVuelo
          WHERE compania = v_compania AND puesto = 'Auxiliar de vuelo'
          ORDER BY RAND() LIMIT 4);
      END LOOP;
      CLOSE c_rutas;
    END;
    SET v_fecha = v_fecha + INTERVAL 1 DAY;
  END WHILE;

  COMMIT;
END$$

DELIMITER ;

-- =========================================
-- 4. DAILY EVENT
-- =========================================

-- Every day at 00:05, server time. The backend also calls the procedure at startup.
CREATE EVENT ev_generar_vuelos
  ON SCHEDULE EVERY 1 DAY
  STARTS CURRENT_DATE + INTERVAL 1 DAY + INTERVAL 5 MINUTE
  DO CALL generar_vuelos();
