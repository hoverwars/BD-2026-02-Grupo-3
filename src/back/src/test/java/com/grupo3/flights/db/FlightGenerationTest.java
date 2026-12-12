package com.grupo3.flights.db;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@SpringBootTest
@Import(EmbeddedDatabaseConfig.class)
class FlightGenerationTest {

    @Autowired
    private JdbcClient jdbc;

    @Test
    void startupCreatesOneFlightPerRouteAndDay() {
        assertThat(count("SELECT COUNT(*) FROM Vuelo")).isEqualTo(expectedFlights());
    }

    @Test
    void generationOnlyFillsWhatIsMissing() {
        generate();
        assertThat(count("SELECT COUNT(*) FROM Vuelo")).isEqualTo(expectedFlights());

        String lastDays = "SELECT idVuelo FROM Vuelo WHERE fecha > CURRENT_DATE + INTERVAL 80 DAY";
        jdbc.sql("DELETE FROM PersonalEnVuelo WHERE vuelo IN (" + lastDays + ")").update();
        jdbc.sql("DELETE FROM Vuelo WHERE fecha > CURRENT_DATE + INTERVAL 80 DAY").update();

        generate();
        assertThat(count("SELECT COUNT(*) FROM Vuelo")).isEqualTo(expectedFlights());
    }

    @Test
    void aircraftAndPilotsBelongToTheCompanyOfTheFlight() {
        assertThat(count("""
                SELECT COUNT(*) FROM Vuelo v
                JOIN Avion a ON a.numAvion = v.avion
                JOIN Piloto p ON p.idPiloto = v.piloto
                JOIN Piloto c ON c.idPiloto = v.copiloto
                WHERE a.compania <> v.compania OR p.compania <> v.compania
                   OR c.compania <> v.compania OR v.piloto = v.copiloto
                """)).isZero();
    }

    @Test
    void gatesBelongToTheAirportsOfTheRoute() {
        assertThat(count("""
                SELECT COUNT(*) FROM Vuelo v
                JOIN Ruta r ON r.numeroRuta = v.ruta
                JOIN Puerta ps ON ps.idPuerta = v.puertaSalida
                JOIN Terminal ts ON ts.idTerminal = ps.terminal
                JOIN Puerta pl ON pl.idPuerta = v.puertaLlegada
                JOIN Terminal tl ON tl.idTerminal = pl.terminal
                WHERE ts.aeropuerto <> r.aeropuertaSalida OR tl.aeropuerto <> r.aeropuertaLlegada
                """)).isZero();
    }

    @Test
    void everyFlightHasFiveCrewMembersOfItsCompany() {
        assertThat(count("""
                SELECT COUNT(*) FROM (
                    SELECT v.idVuelo FROM Vuelo v
                    LEFT JOIN PersonalEnVuelo e ON e.vuelo = v.idVuelo
                    LEFT JOIN PersonalVuelo p
                        ON p.idPersonalVuelo = e.personal AND p.compania = v.compania
                    GROUP BY v.idVuelo
                    HAVING COUNT(p.idPersonalVuelo) <> 5
                        OR SUM(p.puesto = 'Jefe de cabina') <> 1
                ) AS wrongCrews
                """)).isZero();
    }

    private void generate() {
        jdbc.sql("CALL generar_vuelos()").update();
    }

    private int expectedFlights() {
        return count("""
                SELECT COUNT(*) * (DATEDIFF(CURRENT_DATE + INTERVAL 3 MONTH, CURRENT_DATE) + 1)
                FROM Ruta
                """);
    }

    private int count(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }
}
