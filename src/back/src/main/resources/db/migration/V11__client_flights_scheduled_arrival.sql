-- Adds the arrival time planned by the route, to show a delayed arrival next to it.

CREATE OR REPLACE VIEW vista_vuelos_cliente AS
SELECT
  b.cliente             AS idCliente,
  b.idBoleto            AS idBoleto,
  b.factura             AS idFactura,
  b.fechaCompra         AS fechaCompra,
  b.precio              AS precio,
  t.idTrayecto          AS idTrayecto,
  t.asiento             AS asiento,
  t.clase               AS clase,
  v.idVuelo             AS idVuelo,
  v.estado              AS estado,
  v.fecha               AS fecha,
  v.salidaReal          AS salida,
  r.salidaPlaneada      AS salidaPlaneada,
  v.llegadaReal         AS llegada,
  r.llegadaPlaneada     AS llegadaPlaneada,
  r.numeroRuta          AS numeroRuta,
  c.nombre              AS compania,
  origen.codigo_IATA    AS origen,
  origen.nombre         AS aeropuertoOrigen,
  origen.ciudad         AS ciudadOrigen,
  terminalSalida.nombre AS terminalSalida,
  puertaSalida.nombre   AS puertaSalida,
  destino.codigo_IATA    AS destino,
  destino.nombre         AS aeropuertoDestino,
  destino.ciudad         AS ciudadDestino,
  terminalLlegada.nombre AS terminalLlegada,
  puertaLlegada.nombre   AS puertaLlegada,
  m.numeroMaleta        AS numeroMaleta,
  m.tipo                AS tipoMaleta,
  m.peso                AS peso,
  m.largo               AS largo,
  m.ancho               AS ancho,
  m.altura              AS altura
FROM Boleto b
JOIN Trayecto t ON t.boleto = b.idBoleto
JOIN Vuelo v ON v.idVuelo = t.trayecto
JOIN Ruta r ON r.numeroRuta = v.ruta
JOIN Compania c ON c.idCompania = v.compania
JOIN Aeropuerto origen ON origen.codigo_IATA = r.aeropuertaSalida
JOIN Aeropuerto destino ON destino.codigo_IATA = r.aeropuertaLlegada
JOIN Puerta puertaSalida ON puertaSalida.idPuerta = v.puertaSalida
JOIN Terminal terminalSalida ON terminalSalida.idTerminal = puertaSalida.terminal
JOIN Puerta puertaLlegada ON puertaLlegada.idPuerta = v.puertaLlegada
JOIN Terminal terminalLlegada ON terminalLlegada.idTerminal = puertaLlegada.terminal
LEFT JOIN Maleta m ON m.boleto = b.idBoleto;
