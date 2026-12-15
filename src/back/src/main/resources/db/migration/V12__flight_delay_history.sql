-- History of the times of the flights that were delayed.

CREATE TABLE HistorialRetraso (
  idHistorial      INT       NOT NULL AUTO_INCREMENT,
  vuelo            INT       NOT NULL,
  salidaAnterior   TIME      NOT NULL,
  salidaNueva      TIME      NOT NULL,
  llegadaAnterior  TIME      NOT NULL,
  llegadaNueva     TIME      NOT NULL,
  fechaRegistro    DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (idHistorial),
  INDEX fk_HistorialRetraso_Vuelo1_idx (vuelo),
  CONSTRAINT fk_HistorialRetraso_Vuelo1
    FOREIGN KEY (vuelo) REFERENCES Vuelo (idVuelo)
    ON DELETE CASCADE ON UPDATE NO ACTION
);

DELIMITER $$

-- Fires for every update of a flight: only a change of departure time is recorded.
CREATE TRIGGER trg_vuelo_retraso
AFTER UPDATE ON Vuelo
FOR EACH ROW
BEGIN
  IF NEW.salidaReal <> OLD.salidaReal THEN
    INSERT INTO HistorialRetraso (vuelo, salidaAnterior, salidaNueva, llegadaAnterior, llegadaNueva)
    VALUES (NEW.idVuelo, OLD.salidaReal, NEW.salidaReal, OLD.llegadaReal, NEW.llegadaReal);
  END IF;
END$$

DELIMITER ;
