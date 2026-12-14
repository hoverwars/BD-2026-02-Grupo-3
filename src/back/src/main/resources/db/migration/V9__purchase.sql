-- Flight purchase: generated identifiers and one passenger per seat.

-- The identifiers are referenced by foreign keys, which blocks MODIFY while checks are enabled.
SET FOREIGN_KEY_CHECKS = 0;
ALTER TABLE Factura MODIFY idFactura INT NOT NULL AUTO_INCREMENT;
ALTER TABLE Boleto MODIFY idBoleto INT NOT NULL AUTO_INCREMENT;
ALTER TABLE Trayecto MODIFY idTrayecto INT NOT NULL AUTO_INCREMENT;
SET FOREIGN_KEY_CHECKS = 1;

-- The database refuses to sell a seat of a flight twice.
ALTER TABLE Trayecto ADD CONSTRAINT uq_Trayecto_vuelo_asiento UNIQUE (trayecto, asiento);
