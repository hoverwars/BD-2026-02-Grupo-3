package com.grupo3.flights.controller;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;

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
                .andExpect(jsonPath("$[0].routeNumber")
                        .value("AN001"))
                .andExpect(jsonPath("$[0].originCode")
                        .value("BOG"))
                .andExpect(jsonPath("$[0].destinationCode")
                        .value("MDE"))
                .andExpect(jsonPath("$[0].date")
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
}