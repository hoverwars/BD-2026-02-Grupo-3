-- Random flight delays: every 5 minutes, some of the flights about to depart are pushed back.

DELIMITER $$

-- p_probabilidad: chance, for each eligible flight, to be delayed during this call.
-- Eligible: scheduled flights of today departing within the next 2 hours.
CREATE PROCEDURE generar_retrasos(IN p_probabilidad DOUBLE)
BEGIN
  -- Single-table UPDATE: assignments run left to right, so llegadaReal
  -- reads the already delayed salidaReal and gets the same delay.
  UPDATE Vuelo
  SET estado = 'Retrasado',
      salidaReal = ADDTIME(salidaReal, SEC_TO_TIME(FLOOR(3 + RAND() * 22) * 300)), -- 15 to 120 min
      llegadaReal = ADDTIME(llegadaReal, TIMEDIFF(salidaReal,
          (SELECT salidaPlaneada FROM Ruta WHERE numeroRuta = Vuelo.ruta)))
  WHERE fecha = CURRENT_DATE
    AND estado = 'Programado'
    AND salidaReal > CURRENT_TIME
    AND salidaReal <= ADDTIME(CURRENT_TIME, '02:00:00')
    AND llegadaReal < '22:00:00' -- a delayed arrival never goes past midnight
    AND RAND() < p_probabilidad;
END$$

DELIMITER ;

-- A flight gets about 24 draws before departure: with 1 %, about 1 flight in 5 is delayed.
CREATE EVENT ev_generar_retrasos
  ON SCHEDULE EVERY 5 MINUTE
  DO CALL generar_retrasos(0.01);
