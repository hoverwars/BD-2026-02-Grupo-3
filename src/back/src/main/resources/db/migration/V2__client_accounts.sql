-- Client accounts: generated identifiers and uniqueness rules.

-- Both columns are referenced by foreign keys, which blocks MODIFY while checks are enabled.
SET FOREIGN_KEY_CHECKS = 0;
ALTER TABLE Cliente MODIFY idCliente INT NOT NULL AUTO_INCREMENT;
ALTER TABLE Persona MODIFY idPersona INT NOT NULL AUTO_INCREMENT;
SET FOREIGN_KEY_CHECKS = 1;

-- 254 is the longest valid email address.
ALTER TABLE Cliente MODIFY correo VARCHAR(254) NOT NULL;
ALTER TABLE Cliente ADD CONSTRAINT uq_Cliente_correo UNIQUE (correo);

ALTER TABLE Persona ADD CONSTRAINT uq_Persona_documento UNIQUE (documento);
ALTER TABLE Persona ADD CONSTRAINT uq_Persona_client UNIQUE (client);
