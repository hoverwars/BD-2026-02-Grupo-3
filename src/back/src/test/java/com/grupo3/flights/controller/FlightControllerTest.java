package com.grupo3.flights.controller;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    private final LocalDate date =
            LocalDate.now().plusDays(1);

    @Test
    void returnsAirports() throws Exception {

        mockMvc.perform(get("/api/airports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].code").exists())
                .andExpect(jsonPath("$[0].city").exists());
    }

    @Test
    void searchesFlightsWithAllFilters() throws Exception {

        // Arrange: use deterministic prices.
        jdbc.sql("""
                UPDATE Vuelo v
                JOIN Ruta r ON v.ruta = r.numeroRuta
                SET v.precio = CASE
                    WHEN v.ruta = 'AN001' THEN 200000
                    ELSE 500000
                END
                WHERE r.aeropuertaSalida = 'BOG'
                  AND r.aeropuertaLlegada = 'MDE'
                  AND v.fecha = :date
                """)
                .param("date", date)
                .update();

        // Act and Assert.
        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "MDE")
                        .param("date", date.toString())
                        .param("maxPrice", "200000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].flights[0].routeNumber")
                        .value("AN001"))
                .andExpect(jsonPath("$[0].flights[0].originCode")
                        .value("BOG"))
                .andExpect(jsonPath("$[0].flights[0].destinationCode")
                        .value("MDE"))
                .andExpect(jsonPath("$[0].flights[0].date")
                        .value(date.toString()))
                .andExpect(jsonPath("$[0].price")
                        .value(200000));
    }

    @Test
    void searchesWithoutMaximumPrice() throws Exception {

        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "MDE")
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test
    void returnsEmptyListWhenNoFlightsMatch()
            throws Exception {

        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "MDE")
                        .param("date", date.toString())
                        .param("maxPrice", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsSameAirport() throws Exception {

        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "BOG")
                        .param("date", date.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("SAME_AIRPORT"));
    }

    @Test
    void rejectsInvalidAirport() throws Exception {

        mockMvc.perform(get("/api/flights")
                        .param("origin", "ZZZ")
                        .param("destination", "MDE")
                        .param("date", date.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_AIRPORT"));
    }

    @Test
    void rejectsNegativePrice() throws Exception {

        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "MDE")
                        .param("date", date.toString())
                        .param("maxPrice", "-100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_MAX_PRICE"));
    }

    @Test
    void rejectsPastDate() throws Exception {

        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "MDE")
                        .param("date", LocalDate.now()
                                .minusDays(1).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_FLIGHT_DATE"));
    }

    @Test
    void offersConnectingJourneysCheapestFirst() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 100000);
        fly("AN007", "14:00", "15:00", 200000);
        fly("SW001", "08:00", "09:00", 500000);

        search("BOG", "CLO")
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].price").value(300000))
                .andExpect(jsonPath("$[0].flights[*].routeNumber", contains("AN001", "AN007")))
                .andExpect(jsonPath("$[1].price").value(500000))
                .andExpect(jsonPath("$[1].flights[*].routeNumber", contains("SW001")));
    }

    @Test
    void sortsByPriceOrByDeparture() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 300000);
        fly("AN003", "09:00", "10:00", 100000);
        fly("AN004", "12:00", "13:00", 200000);

        sorted("price").andExpect(jsonPath("$[*].flights[0].routeNumber", contains("AN003", "AN004", "AN001")));
        sorted("departure")
                .andExpect(jsonPath("$[*].flights[0].routeNumber", contains("AN001", "AN003", "AN004")));
        sorted("departureDesc")
                .andExpect(jsonPath("$[*].flights[0].routeNumber", contains("AN004", "AN003", "AN001")));
    }

    @Test
    void rejectsAnUnknownSort() throws Exception {
        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "MDE")
                        .param("date", date.toString())
                        .param("sort", "company"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SORT"));
    }

    @Test
    void offersUpToTwoConnections() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 100000);
        fly("AN006", "08:00", "09:00", 100000);
        fly("CO007", "10:00", "11:00", 100000);
        fly("CO016", "12:00", "13:00", 100000);

        search("BOG", "BGA")
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].flights[*].routeNumber", contains("AN001", "AN006", "CO007")));
        // Four flights would be needed.
        search("BOG", "PEI").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void needsFortyFiveMinutesBetweenTwoFlights() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 100000);
        fly("AN006", "07:44", "08:44", 100000);

        search("BOG", "CLO").andExpect(jsonPath("$.length()").value(0));

        fly("AN006", "07:45", "08:45", 100000);

        search("BOG", "CLO").andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void neverVisitsAnAirportTwice() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 100000);
        fly("AN002", "08:00", "09:00", 100000);
        fly("AN003", "10:00", "11:00", 100000);

        search("BOG", "MDE")
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].flights.length()").value(1))
                .andExpect(jsonPath("$[1].flights.length()").value(1));
    }

    @Test
    void appliesTheMaximumPriceToTheWholeJourney() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 200000);
        fly("AN007", "14:00", "15:00", 200000);

        mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "CLO")
                        .param("date", date.toString())
                        .param("maxPrice", "399999"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void returnsTheJourneyOfSomeFlights() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 100000);
        fly("AN007", "14:00", "15:00", 200000);

        itinerary(flightId("AN001") + "," + flightId("AN007"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(300000))
                .andExpect(jsonPath("$.flights[*].originCode", contains("BOG", "MDE")));
    }

    @Test
    void rejectsAJourneyThatDoesNotConnect() throws Exception {
        onlyFlights();
        fly("AN001", "06:00", "07:00", 100000);
        fly("AN007", "14:00", "15:00", 200000);

        itinerary(flightId("AN007") + "," + flightId("AN001"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_ITINERARY"));
        itinerary("1,2,3,4")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_ITINERARY"));
        itinerary("999999999")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FLIGHT_NOT_FOUND"));
        mockMvc.perform(get("/api/itineraries"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("REQUIRED_FIELD"));
    }

    private ResultActions search(String origin, String destination) throws Exception {
        return mockMvc.perform(get("/api/flights")
                        .param("origin", origin)
                        .param("destination", destination)
                        .param("date", date.toString()))
                .andExpect(status().isOk());
    }

    private ResultActions sorted(String sort) throws Exception {
        return mockMvc.perform(get("/api/flights")
                        .param("origin", "BOG")
                        .param("destination", "MDE")
                        .param("date", date.toString())
                        .param("sort", sort))
                .andExpect(status().isOk());
    }

    private ResultActions itinerary(String flightIds) throws Exception {
        return mockMvc.perform(get("/api/itineraries").param("flights", flightIds));
    }

    /** Takes every flight of the day off sale, so a test chooses the ones it needs. */
    private void onlyFlights() {
        jdbc.sql("UPDATE Vuelo SET estado = 'Cancelado' WHERE fecha = :date")
                .param("date", date)
                .update();
    }

    private void fly(String route, String departure, String arrival, int price) {
        jdbc.sql("""
                UPDATE Vuelo
                SET estado = 'Programado', salidaReal = :departure, llegadaReal = :arrival, precio = :price
                WHERE ruta = :route AND fecha = :date
                """)
                .param("departure", departure)
                .param("arrival", arrival)
                .param("price", price)
                .param("route", route)
                .param("date", date)
                .update();
    }

    private int flightId(String route) {
        return jdbc.sql("SELECT idVuelo FROM Vuelo WHERE ruta = :route AND fecha = :date")
                .param("route", route)
                .param("date", date)
                .query(Integer.class)
                .single();
    }
}
