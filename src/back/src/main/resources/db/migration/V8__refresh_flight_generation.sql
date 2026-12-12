DROP PROCEDURE IF EXISTS generar_vuelos;

DELIMITER $$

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
      DECLARE c_rutas CURSOR FOR SELECT numeroRuta,
                                        salidaPlaneada, llegadaPlaneada,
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