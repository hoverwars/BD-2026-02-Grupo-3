package com.grupo3.flights.persistence;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.DailyPriceEntity;
import com.grupo3.flights.model.FlightDetailsEntity;
import com.grupo3.flights.model.FlightSearchCriteria;

@Repository
public class JdbcFlightRepository
        implements IFlightRepository {

    private final JdbcClient jdbc;

    public JdbcFlightRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Airport> findAirports() {

        return jdbc.sql("""
                SELECT codigo_IATA, nombre, ciudad
                FROM Aeropuerto
                ORDER BY ciudad, codigo_IATA
                """)
                .query((rs, rowNum) -> new Airport(
                        rs.getString("codigo_IATA"),
                        rs.getString("nombre"),
                        rs.getString("ciudad")))
                .list();
    }

    @Override
    public List<FlightDetailsEntity> findByIds(Collection<Integer> flightIds) {
        return jdbc.sql("""
                SELECT v.idVuelo, v.ruta, v.fecha, v.salidaReal, v.llegadaReal, v.precio, v.estado,
                       r.salidaPlaneada, r.llegadaPlaneada,
                       c.nombre AS compania,
                       origen.codigo_IATA AS origen, origen.ciudad AS ciudadOrigen,
                       destino.codigo_IATA AS destino, destino.ciudad AS ciudadDestino
                FROM Vuelo v
                JOIN Ruta r ON r.numeroRuta = v.ruta
                JOIN Compania c ON c.idCompania = v.compania
                JOIN Aeropuerto origen ON origen.codigo_IATA = r.aeropuertaSalida
                JOIN Aeropuerto destino ON destino.codigo_IATA = r.aeropuertaLlegada
                WHERE v.idVuelo IN (:flightIds)
                """)
                .param("flightIds", flightIds)
                .query((rs, rowNum) -> new FlightDetailsEntity(
                        rs.getInt("idVuelo"),
                        rs.getString("ruta"),
                        rs.getObject("fecha", LocalDate.class),
                        rs.getObject("salidaReal", LocalTime.class),
                        rs.getObject("salidaPlaneada", LocalTime.class),
                        rs.getObject("llegadaReal", LocalTime.class),
                        rs.getObject("llegadaPlaneada", LocalTime.class),
                        rs.getBigDecimal("precio"),
                        rs.getString("estado"),
                        rs.getString("compania"),
                        rs.getString("origen"),
                        rs.getString("ciudadOrigen"),
                        rs.getString("destino"),
                        rs.getString("ciudadDestino")))
                .list();
    }

    @Override
    public List<DailyPriceEntity> findDailyPrices(String origin, String destination, LocalDate from, LocalDate to,
            LocalDateTime now) {
        return jdbc.sql("""
                SELECT v.fecha, MIN(v.precio) AS precioMinimo, COUNT(*) AS vuelos
                FROM Vuelo v
                JOIN Ruta r ON r.numeroRuta = v.ruta
                WHERE r.aeropuertaSalida = :origin
                  AND r.aeropuertaLlegada = :destination
                  AND v.fecha BETWEEN :from AND :to
                  AND v.estado IN ('Programado', 'Retrasado')
                  AND TIMESTAMP(v.fecha, v.salidaReal) > :now
                GROUP BY v.fecha
                ORDER BY v.fecha
                """)
                .param("origin", origin)
                .param("destination", destination)
                .param("from", from)
                .param("to", to)
                .param("now", now)
                .query((rs, rowNum) -> new DailyPriceEntity(
                        rs.getObject("fecha", LocalDate.class),
                        rs.getBigDecimal("precioMinimo"),
                        rs.getInt("vuelos")))
                .list();
    }

    /** One query per number of flights (1, 2 and 3), joined end to end on their airports. */
    @Override
    public List<List<Integer>> searchItineraries(FlightSearchCriteria criteria, Duration minLayover,
            LocalDateTime now) {

        String sql = """
                WITH disponibles AS (
                    SELECT v.idVuelo AS id, v.precio,
                           v.salidaReal AS salida, v.llegadaReal AS llegada,
                           r.aeropuertaSalida AS origen, r.aeropuertaLlegada AS destino
                    FROM Vuelo v
                    JOIN Ruta r ON r.numeroRuta = v.ruta
                    WHERE v.fecha = :date
                      AND v.estado IN ('Programado', 'Retrasado')
                      AND TIMESTAMP(v.fecha, v.salidaReal) > :now
                )
                SELECT vuelo1, vuelo2, vuelo3
                FROM (
                    SELECT a.id AS vuelo1, NULL AS vuelo2, NULL AS vuelo3,
                           a.precio AS total, 1 AS vuelos, a.salida AS salida
                    FROM disponibles a
                    WHERE a.origen = :origin AND a.destino = :destination

                    UNION ALL

                    SELECT a.id, b.id, NULL, a.precio + b.precio, 2, a.salida
                    FROM disponibles a
                    JOIN disponibles b
                      ON b.origen = a.destino
                     AND b.salida >= ADDTIME(a.llegada, SEC_TO_TIME(:minLayover))
                    WHERE a.origen = :origin AND b.destino = :destination
                      AND a.destino <> :destination
                      AND a.llegada > a.salida

                    UNION ALL

                    SELECT a.id, b.id, c.id, a.precio + b.precio + c.precio, 3, a.salida
                    FROM disponibles a
                    JOIN disponibles b
                      ON b.origen = a.destino
                     AND b.salida >= ADDTIME(a.llegada, SEC_TO_TIME(:minLayover))
                    JOIN disponibles c
                      ON c.origen = b.destino
                     AND c.salida >= ADDTIME(b.llegada, SEC_TO_TIME(:minLayover))
                    WHERE a.origen = :origin AND c.destino = :destination
                      AND a.destino <> :destination
                      AND b.destino NOT IN (:origin, :destination)
                      AND a.llegada > a.salida
                      AND b.llegada > b.salida
                ) AS itinerarios
                """;

        if (criteria.maxPrice() != null) {
            sql += " WHERE total <= :maxPrice ";
        }

        sql += " ORDER BY " + switch (criteria.sort()) {
            case PRICE -> "total, vuelos, salida";
            case DEPARTURE -> "salida, total, vuelos";
            case DEPARTURE_DESC -> "salida DESC, total, vuelos";
        } + ", vuelo1, vuelo2, vuelo3";

        var statement = jdbc.sql(sql)
                .param("origin", criteria.origin())
                .param("destination", criteria.destination())
                .param("date", criteria.date())
                .param("minLayover", minLayover.toSeconds())
                .param("now", now);

        if (criteria.maxPrice() != null) {
            statement.param("maxPrice", criteria.maxPrice());
        }

        return statement.query((rs, rowNum) -> {
            List<Integer> flightIds = new ArrayList<>();
            for (int column = 1; column <= 3; column++) {
                int flightId = rs.getInt(column);
                if (!rs.wasNull()) {
                    flightIds.add(flightId);
                }
            }
            return flightIds;
        }).list();
    }
}
