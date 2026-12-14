package com.grupo3.flights.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class PurchaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcClient jdbc;

    private final MockHttpSession session = new MockHttpSession();
    private int flightId;

    @BeforeEach
    void logIn() throws Exception {
        mockMvc.perform(post("/api/clients").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"documentNumber": "CC-9", "firstNames": "Ana", "lastNames": "Gómez",
                                 "birthDate": "1990-05-17", "email": "ana9@example.com",
                                 "password": "s3cret-password"}
                                """))
                .andExpect(status().isCreated());
        flightId = jdbc.sql("SELECT MIN(idVuelo) FROM Vuelo WHERE fecha = CURRENT_DATE + INTERVAL 1 DAY")
                .query(Integer.class).single();
    }

    @Test
    void returnsOneFlight() throws Exception {
        mockMvc.perform(get("/api/flights/" + flightId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(flightId))
                .andExpect(jsonPath("$.originCode").exists())
                .andExpect(jsonPath("$.price").isNumber());

        mockMvc.perform(get("/api/flights/999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FLIGHT_NOT_FOUND"));
    }

    @Test
    void buysAFlight() throws Exception {
        purchase(session, flightId)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceId").isNumber())
                .andExpect(jsonPath("$.ticketId").isNumber())
                .andExpect(jsonPath("$.seat").value("1A"))
                .andExpect(jsonPath("$.flight.id").value(flightId))
                .andExpect(jsonPath("$.cardNumber").doesNotExist());
    }

    @Test
    void delayedFlightsCanBeBought() throws Exception {
        setFlight("estado = 'Retrasado'");

        purchase(session, flightId).andExpect(status().isCreated());
    }

    @Test
    void cancelledFlightsCannotBeBought() throws Exception {
        setFlight("estado = 'Cancelado'");

        assertNotAvailable();
    }

    @Test
    void departedFlightsCannotBeBought() throws Exception {
        setFlight("fecha = '2000-01-01'");

        assertNotAvailable();
    }

    @Test
    void rejectsAnUnknownFlight() throws Exception {
        purchase(session, 999999999)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FLIGHT_NOT_FOUND"));
    }

    @Test
    void requiresALoggedInClient() throws Exception {
        purchase(new MockHttpSession(), flightId)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NOT_AUTHENTICATED"));
    }

    private void assertNotAvailable() throws Exception {
        purchase(session, flightId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FLIGHT_NOT_AVAILABLE"));
    }

    private void setFlight(String assignment) {
        jdbc.sql("UPDATE Vuelo SET " + assignment + " WHERE idVuelo = :id").param("id", flightId).update();
    }

    private ResultActions purchase(MockHttpSession client, int flight) throws Exception {
        return mockMvc.perform(post("/api/purchases").session(client)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"flightId": %d,
                         "payment": {"method": "TARJETA_CREDITO", "cardHolder": "Ana Gomez",
                                     "cardNumber": "4242424242424242", "expiry": "12/99", "cvv": "123"},
                         "luggage": []}
                        """.formatted(flight)));
    }
}
