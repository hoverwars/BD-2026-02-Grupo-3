package com.grupo3.flights.persistence;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightDetailsEntity;
import com.grupo3.flights.model.FlightSearchCriteria;
import com.grupo3.flights.model.FlightSearchResult;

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
    public Optional<FlightDetailsEntity> findById(int flightId) {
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
                WHERE v.idVuelo = :flightId
                """)
                .param("flightId", flightId)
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
                .optional();
    }

    @Override
    public List<FlightSearchResult> search(
            FlightSearchCriteria criteria) {

        String sql = """
                SELECT
                    v.idVuelo,
                    r.numeroRuta,
                    v.fecha,
                    v.salidaReal,
                    r.salidaPlaneada,
                    v.llegadaReal,
                    r.llegadaPlaneada,
                    v.precio,
                    v.estado,
                    c.nombre AS compania,
                    origen.codigo_IATA AS origen,
                    origen.ciudad AS ciudadOrigen,
                    destino.codigo_IATA AS destino,
                    destino.ciudad AS ciudadDestino
                FROM Vuelo v
                INNER JOIN Ruta r
                    ON v.ruta = r.numeroRuta
                INNER JOIN Compania c
                    ON v.compania = c.idCompania
                INNER JOIN Aeropuerto origen
                    ON r.aeropuertaSalida =
                       origen.codigo_IATA
                INNER JOIN Aeropuerto destino
                    ON r.aeropuertaLlegada =
                       destino.codigo_IATA
                WHERE r.aeropuertaSalida = :origin
                    AND r.aeropuertaLlegada = :destination
                    AND v.fecha = :date
                    AND v.estado IN ('Programado', 'Retrasado')
                """;

        if (criteria.maxPrice() != null) {
            sql += " AND v.precio <= :maxPrice ";
        }

        sql += " ORDER BY v.precio ASC, v.idVuelo ASC";

        var statement = jdbc.sql(sql)
                .param("origin", criteria.origin())
                .param("destination", criteria.destination())
                .param("date", criteria.date());

        if (criteria.maxPrice() != null) {
            statement.param("maxPrice", criteria.maxPrice());
        }

        return statement.query(
                (rs, rowNum) -> new FlightSearchResult(
                        rs.getInt("idVuelo"),
                        rs.getString("numeroRuta"),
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
                        rs.getString("ciudadDestino")
                )).list();
    }
}