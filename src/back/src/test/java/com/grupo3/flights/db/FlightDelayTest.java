package com.grupo3.flights.db;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.model.FlightSearchCriteria;
import com.grupo3.flights.model.FlightSort;
import com.grupo3.flights.persistence.IFlightRepository;

/**
 * The clock of the database session is frozen at 07:00, so the eligible flights (departing in the
 * next 2 hours) do not depend on the time the tests run.
 */
@SpringBootTest
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class FlightDelayTest {

    private static final String ELIGIBLE = """
            v.fecha = CURRENT_DATE
            AND r.salidaPlaneada > '07:00:00' AND r.salidaPlaneada <= '09:00:00'
            """;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private IFlightRepository flightRepository;

    @BeforeEach
    void freezeClock() {
        jdbc.sql("SET timestamp = UNIX_TIMESTAMP(CONCAT(CURRENT_DATE, ' 07:00:00'))").update();
    }

    @AfterEach
    void restoreClock() {
        jdbc.sql("SET timestamp = DEFAULT").update();
    }

    @Test
    void nothingIsDelayedWithProbabilityZero() {
        delay(0);

        assertThat(countDelayed()).isZero();
    }

    @Test
    void onlyFlightsAboutToDepartAreDelayed() {
        delay(1);

        assertThat(count("SELECT COUNT(*) FROM Vuelo v JOIN Ruta r ON r.numeroRuta = v.ruta WHERE "
                + ELIGIBLE)).isPositive().isEqualTo(countDelayed());
        assertThat(count("SELECT COUNT(*) FROM Vuelo v JOIN Ruta r ON r.numeroRuta = v.ruta WHERE "
                + ELIGIBLE + " AND v.estado = 'Retrasado'")).isEqualTo(countDelayed());
    }

    @Test
    void departureAndArrivalGetTheSameDelayBetween15And120Minutes() {
        delay(1);

        assertThat(count("""
                SELECT COUNT(*) FROM Vuelo v JOIN Ruta r ON r.numeroRuta = v.ruta
                WHERE v.estado = 'Retrasado'
                  AND (TIMEDIFF(v.salidaReal, r.salidaPlaneada)
                         <> TIMEDIFF(v.llegadaReal, r.llegadaPlaneada)
                    OR TIMEDIFF(v.salidaReal, r.salidaPlaneada) < '00:15:00'
                    OR TIMEDIFF(v.salidaReal, r.salidaPlaneada) > '02:00:00')
                """)).isZero();
    }

    @Test
    void aFlightIsDelayedOnlyOnce() {
        delay(1);
        String times = "SELECT CONCAT(salidaReal, llegadaReal) FROM Vuelo "
                + "WHERE estado = 'Retrasado' ORDER BY idVuelo";
        List<String> first = jdbc.sql(times).query(String.class).list();

        delay(1);

        assertThat(jdbc.sql(times).query(String.class).list()).isEqualTo(first);
    }

    @Test
    void delayedFlightsStayInTheSearchResults() {
        delay(1);
        var flight = jdbc.sql("""
                SELECT v.idVuelo, v.fecha, r.aeropuertaSalida, r.aeropuertaLlegada
                FROM Vuelo v JOIN Ruta r ON r.numeroRuta = v.ruta
                WHERE v.estado = 'Retrasado'
                LIMIT 1
                """)
                .query((rs, rowNum) -> new Object[] {
                        rs.getInt("idVuelo"),
                        new FlightSearchCriteria(
                                rs.getString("aeropuertaSalida"),
                                rs.getString("aeropuertaLlegada"),
                                rs.getObject("fecha", LocalDate.class),
                                null,
                                FlightSort.PRICE)
                })
                .single();

        int flightId = (int) flight[0];
        // The time the database session is frozen at.
        LocalDateTime now = ((FlightSearchCriteria) flight[1]).date().atTime(7, 0);
        assertThat(flightRepository.searchItineraries((FlightSearchCriteria) flight[1], Duration.ofMinutes(45), now))
                .contains(List.of(flightId));

        assertThat(flightRepository.findByIds(List.of(flightId)))
                .singleElement()
                .satisfies(details -> {
                    assertThat(details.status()).isEqualTo("Retrasado");
                    assertThat(details.departureTime()).isAfter(details.scheduledDepartureTime());
                    assertThat(details.arrivalTime()).isAfter(details.scheduledArrivalTime());
                });
    }

    @Test
    void theTriggerRecordsTheTimesOfEachDelayedFlight() {
        delay(1);

        assertThat(count("SELECT COUNT(*) FROM HistorialRetraso")).isPositive().isEqualTo(countDelayed());
        assertThat(count("""
                SELECT COUNT(*) FROM HistorialRetraso h
                JOIN Vuelo v ON v.idVuelo = h.vuelo
                JOIN Ruta r ON r.numeroRuta = v.ruta
                WHERE h.salidaAnterior = r.salidaPlaneada AND h.llegadaAnterior = r.llegadaPlaneada
                  AND h.salidaNueva = v.salidaReal AND h.llegadaNueva = v.llegadaReal
                """)).isEqualTo(countDelayed());
    }

    @Test
    void anUpdateKeepingTheDepartureTimeRecordsNothing() {
        jdbc.sql("UPDATE Vuelo SET precio = precio + 1000 WHERE fecha = CURRENT_DATE").update();

        assertThat(count("SELECT COUNT(*) FROM HistorialRetraso")).isZero();
    }

    @Test
    void delaysAreScheduledEveryFiveMinutes() {
        assertThat(count("""
                SELECT COUNT(*) FROM information_schema.events
                WHERE event_schema = DATABASE() AND event_name = 'ev_generar_retrasos'
                  AND interval_value = 5 AND interval_field = 'MINUTE'
                """)).isEqualTo(1);
    }

    private void delay(int probability) {
        jdbc.sql("CALL generar_retrasos(:probability)").param("probability", probability).update();
    }

    private int countDelayed() {
        return count("SELECT COUNT(*) FROM Vuelo WHERE estado = 'Retrasado'");
    }

    private int count(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }
}
