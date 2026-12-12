-- Indexes for flight search by origin, destination,
-- date, status and maximum price.

CREATE INDEX idx_ruta_origen_destino
    ON Ruta (aeropuertaSalida, aeropuertaLlegada);

CREATE INDEX idx_vuelo_fecha_estado_precio
    ON Vuelo (fecha, estado, precio);
