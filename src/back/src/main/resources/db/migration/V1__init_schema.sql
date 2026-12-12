-- Initial schema. The database itself (default: aviacion) is created beforehand;
-- Flyway runs this script inside the database configured in application.yml.

-- Tabla Compania
CREATE TABLE Compania (
  idCompania     INT          NOT NULL,
  nombre         VARCHAR(45)  NOT NULL,
  fechaCreacion  DATE         NOT NULL,
  PRIMARY KEY (idCompania)
);

-- Tabla ModeloAvion
CREATE TABLE ModeloAvion (
  idModeloAvion      INT          NOT NULL,
  nombre             VARCHAR(45)  NOT NULL,
  capacidad          INT          NOT NULL,
  autonomiaPlaneada  INT          NOT NULL,
  marca              VARCHAR(45)  NOT NULL,
  PRIMARY KEY (idModeloAvion)
);

-- Tabla Aeropuerto
CREATE TABLE Aeropuerto (
  codigo_IATA  VARCHAR(3)   NOT NULL,
  nombre       VARCHAR(45)  NOT NULL,
  ciudad       VARCHAR(45)  NOT NULL,
  pais         VARCHAR(45)  NOT NULL,
  husoHorario  VARCHAR(45)  NOT NULL,
  PRIMARY KEY (codigo_IATA)
);

-- Tabla Cliente
CREATE TABLE Cliente (
  idCliente         INT          NOT NULL,
  fecha_nacimiento  DATE         NOT NULL,
  correo            VARCHAR(45)  NOT NULL,
  contrasena        VARCHAR(255) NOT NULL,
  PRIMARY KEY (idCliente)
);

-- Tabla Terminal
CREATE TABLE Terminal (
  idTerminal  INT          NOT NULL,
  nombre      VARCHAR(45)  NOT NULL,
  aeropuerto  VARCHAR(3)   NOT NULL,
  PRIMARY KEY (idTerminal),
  INDEX fk_Terminal_Aeropuerto1_idx (aeropuerto),
  CONSTRAINT fk_Terminal_Aeropuerto1
    FOREIGN KEY (aeropuerto) REFERENCES Aeropuerto (codigo_IATA)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Puerta
CREATE TABLE Puerta (
  idPuerta   INT           NOT NULL,
  nombre     VARCHAR(45)   NOT NULL,
  ubicacion  VARCHAR(100)  NOT NULL,
  terminal   INT           NOT NULL,
  PRIMARY KEY (idPuerta),
  INDEX fk_Puerta_Terminal1_idx (terminal),
  CONSTRAINT fk_Puerta_Terminal1
    FOREIGN KEY (terminal) REFERENCES Terminal (idTerminal)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Ruta
CREATE TABLE Ruta (
  numeroRuta         VARCHAR(20)  NOT NULL,
  salidaPlaneada     TIME         NOT NULL,
  llegadaPlaneada    TIME         NOT NULL,
  aeropuertaSalida   VARCHAR(3)   NOT NULL,
  aeropuertaLlegada  VARCHAR(3)   NOT NULL,
  PRIMARY KEY (numeroRuta),
  INDEX fk_Ruta_Aeropuerto1_idx (aeropuertaSalida),
  INDEX fk_Ruta_Aeropuerto2_idx (aeropuertaLlegada),
  CONSTRAINT fk_Ruta_Aeropuerto1
    FOREIGN KEY (aeropuertaSalida) REFERENCES Aeropuerto (codigo_IATA)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Ruta_Aeropuerto2
    FOREIGN KEY (aeropuertaLlegada) REFERENCES Aeropuerto (codigo_IATA)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Avion
CREATE TABLE Avion (
  numAvion          INT   NOT NULL,
  fechaFabricacion  DATE  NOT NULL,
  modelo            INT   NOT NULL,
  compania          INT   NOT NULL,
  PRIMARY KEY (numAvion),
  INDEX fk_Avion_ModeloAvion1_idx (modelo),
  INDEX fk_Avion_Compania1_idx (compania),
  CONSTRAINT fk_Avion_ModeloAvion1
    FOREIGN KEY (modelo) REFERENCES ModeloAvion (idModeloAvion)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Avion_Compania1
    FOREIGN KEY (compania) REFERENCES Compania (idCompania)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Revision
CREATE TABLE Revision (
  idRevision   INT           NOT NULL,
  tipo         VARCHAR(20)   NOT NULL,
  resultado    VARCHAR(20)   NOT NULL,
  fecha        DATE          NOT NULL,
  comentiaros  VARCHAR(300)  NOT NULL,
  avion        INT           NOT NULL,
  PRIMARY KEY (idRevision),
  INDEX fk_Revision_Avion1_idx (avion),
  CONSTRAINT fk_Revision_Avion1
    FOREIGN KEY (avion) REFERENCES Avion (numAvion)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Piloto
CREATE TABLE Piloto (
  idPiloto       INT          NOT NULL,
  diploma        VARCHAR(45)  NOT NULL,
  fechaLicencia  DATE         NOT NULL,
  compania       INT          NOT NULL,
  PRIMARY KEY (idPiloto),
  INDEX fk_Piloto_Compania1_idx (compania),
  CONSTRAINT fk_Piloto_Compania1
    FOREIGN KEY (compania) REFERENCES Compania (idCompania)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla PersonalVuelo
CREATE TABLE PersonalVuelo (
  idPersonalVuelo  INT          NOT NULL,
  puesto           VARCHAR(45)  NOT NULL,
  compania         INT          NOT NULL,
  PRIMARY KEY (idPersonalVuelo),
  INDEX fk_PersonalVuelo_Compania1_idx (compania),
  CONSTRAINT fk_PersonalVuelo_Compania1
    FOREIGN KEY (compania) REFERENCES Compania (idCompania)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Persona
-- Una persona puede ser cliente, piloto y/o personal de vuelo
CREATE TABLE Persona (
  idPersona      INT          NOT NULL,
  documento      VARCHAR(45)  NOT NULL,
  nombres        VARCHAR(45)  NOT NULL,
  apellidos      VARCHAR(45)  NOT NULL,
  client         INT          NULL,
  piloto         INT          NULL,
  personalVuelo  INT          NULL,
  PRIMARY KEY (idPersona),
  INDEX fk_Persona_Cliente_idx (client),
  INDEX fk_Persona_Piloto1_idx (piloto),
  INDEX fk_Persona_PersonalVuelo1_idx (personalVuelo),
  CONSTRAINT fk_Persona_Cliente
    FOREIGN KEY (client) REFERENCES Cliente (idCliente)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Persona_Piloto1
    FOREIGN KEY (piloto) REFERENCES Piloto (idPiloto)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Persona_PersonalVuelo1
    FOREIGN KEY (personalVuelo) REFERENCES PersonalVuelo (idPersonalVuelo)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Vuelo
CREATE TABLE Vuelo (
  idVuelo        INT          NOT NULL,
  estado         VARCHAR(45)  NOT NULL,
  fecha          DATE         NOT NULL,
  salidaReal     TIME         NOT NULL,
  llegadaReal    TIME         NOT NULL,
  precio         FLOAT        NOT NULL,
  ruta         VARCHAR(20)  NOT NULL,
  puertaSalida   INT          NOT NULL,
  puertaLlegada  INT          NOT NULL,
  compania       INT          NOT NULL,
  avion          INT          NOT NULL,
  piloto         INT          NOT NULL,
  copiloto       INT          NOT NULL,
  PRIMARY KEY (idVuelo),
  INDEX fk_Vuelo_Ruta1_idx (ruta),
  INDEX fk_Vuelo_Puerta1_idx (puertaSalida),
  INDEX fk_Vuelo_Puerta2_idx (puertaLlegada),
  INDEX fk_Vuelo_Compania1_idx (compania),
  INDEX fk_Vuelo_Avion1_idx (avion),
  INDEX fk_Vuelo_Piloto1_idx (piloto),
  INDEX fk_Vuelo_Piloto2_idx (copiloto),
  CONSTRAINT fk_Vuelo_Ruta1
    FOREIGN KEY (ruta) REFERENCES Ruta (numeroRuta)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Vuelo_Puerta1
    FOREIGN KEY (puertaSalida) REFERENCES Puerta (idPuerta)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Vuelo_Puerta2
    FOREIGN KEY (puertaLlegada) REFERENCES Puerta (idPuerta)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Vuelo_Compania1
    FOREIGN KEY (compania) REFERENCES Compania (idCompania)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Vuelo_Avion1
    FOREIGN KEY (avion) REFERENCES Avion (numAvion)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Vuelo_Piloto1
    FOREIGN KEY (piloto) REFERENCES Piloto (idPiloto)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Vuelo_Piloto2
    FOREIGN KEY (copiloto) REFERENCES Piloto (idPiloto)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla PersonalEnVuelo (enlace N:M PersonalVuelo <-> Vuelo)
CREATE TABLE PersonalEnVuelo (
  personal  INT  NOT NULL,
  vuelo     INT  NOT NULL,
  PRIMARY KEY (personal, vuelo),
  INDEX fk_PersonalVuelo_has_Vuelo_Vuelo1_idx (vuelo),
  INDEX fk_PersonalVuelo_has_Vuelo_PersonalVuelo1_idx (personal),
  CONSTRAINT fk_PersonalVuelo_has_Vuelo_PersonalVuelo1
    FOREIGN KEY (personal) REFERENCES PersonalVuelo (idPersonalVuelo)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_PersonalVuelo_has_Vuelo_Vuelo1
    FOREIGN KEY (vuelo) REFERENCES Vuelo (idVuelo)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Factura
CREATE TABLE Factura (
  idFactura    INT          NOT NULL,
  precio       FLOAT        NOT NULL,
  fechaCompra  DATETIME     NOT NULL,
  metodoPago   VARCHAR(45)  NOT NULL,
  cliente      INT          NOT NULL,
  PRIMARY KEY (idFactura),
  INDEX fk_Factura_Cliente1_idx (cliente),
  CONSTRAINT fk_Factura_Cliente1
    FOREIGN KEY (cliente) REFERENCES Cliente (idCliente)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Boleto
-- Una factura corresponde a un unico boleto (relacion 1:1)
CREATE TABLE Boleto (
  idBoleto     INT       NOT NULL,
  fechaCompra  DATETIME  NOT NULL,
  precio       FLOAT     NOT NULL,
  cliente      INT       NOT NULL,
  factura      INT       NOT NULL,
  PRIMARY KEY (idBoleto),
  INDEX fk_Boleto_Cliente1_idx (cliente),
  UNIQUE INDEX fk_Boleto_Factura1_idx (factura),
  CONSTRAINT fk_Boleto_Cliente1
    FOREIGN KEY (cliente) REFERENCES Cliente (idCliente)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Boleto_Factura1
    FOREIGN KEY (factura) REFERENCES Factura (idFactura)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Maleta
CREATE TABLE Maleta (
  numeroMaleta  VARCHAR(45)  NOT NULL,
  tipo          VARCHAR(15)  NOT NULL,
  peso          FLOAT        NOT NULL,
  largo         FLOAT        NOT NULL,
  ancho         FLOAT        NOT NULL,
  altura        FLOAT        NOT NULL,
  boleto        INT          NOT NULL,
  PRIMARY KEY (numeroMaleta),
  INDEX fk_Maleta_Boleto1_idx (boleto),
  CONSTRAINT fk_Maleta_Boleto1
    FOREIGN KEY (boleto) REFERENCES Boleto (idBoleto)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);

-- Tabla Trayecto
CREATE TABLE Trayecto (
  idTrayecto  INT          NOT NULL,
  asiento     VARCHAR(45)  NOT NULL,
  estado      VARCHAR(45)  NOT NULL,
  clase       VARCHAR(10)  NOT NULL,
  boleto      INT          NOT NULL,
  trayecto    INT          NOT NULL, 
  PRIMARY KEY (idTrayecto),
  INDEX fk_Trayecto_Boleto1_idx (boleto),
  INDEX fk_Trayecto_Vuelo1_idx (trayecto),
  CONSTRAINT fk_Trayecto_Boleto1
    FOREIGN KEY (boleto) REFERENCES Boleto (idBoleto)
    ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT fk_Trayecto_Vuelo1
    FOREIGN KEY (trayecto) REFERENCES Vuelo (idVuelo)
    ON DELETE NO ACTION ON UPDATE NO ACTION
);
