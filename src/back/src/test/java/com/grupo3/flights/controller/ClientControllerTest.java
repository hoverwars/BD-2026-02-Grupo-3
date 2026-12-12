package com.grupo3.flights.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class ClientControllerTest {

    private static final String REGISTRATION = """
            {"documentNumber": "CC-1", "firstNames": "Ana", "lastNames": "Gómez",
             "birthDate": "1990-05-17", "email": "ana@example.com", "password": "s3cret-password"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registrationLogsInAndLogoutEndsTheSession() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/api/clients").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTRATION))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(get("/api/clients/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstNames").value("Ana"));

        mockMvc.perform(post("/api/clients/logout").session(session))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clients/me").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("NOT_AUTHENTICATED"));
    }

    @Test
    void errorsCarryACode() throws Exception {
        mockMvc.perform(post("/api/clients/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "nobody@example.com", "password": "s3cret-password"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));

        mockMvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"birthDate": "not-a-date"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
}
