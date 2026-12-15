package com.grupo3.flights.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;

/** Uses the placeholder frontend of {@code src/test/resources/static}. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabaseConfig.class)
class SpaWebConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rootShowsTheFrontend() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "/index.html", "/login", "/my-flights/12", "/checkout/5" })
    void pagesAnswerWithTheFrontend(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("spa-test-page")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "/api/unknown", "/assets/missing.js" })
    void unknownApiRoutesAndFilesAreNotFound(String path) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isNotFound());
    }
}
