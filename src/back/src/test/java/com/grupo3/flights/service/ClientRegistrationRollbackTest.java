package com.grupo3.flights.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;
import com.grupo3.flights.persistence.ClientRepository;
import com.grupo3.flights.persistence.PersonRepository;

@SpringBootTest
@Import(EmbeddedDatabaseConfig.class)
class ClientRegistrationRollbackTest {

    @Autowired
    private ClientService service;

    @Autowired
    private ClientRepository clients;

    @MockitoBean
    private PersonRepository persons;

    @Test
    void noClientIsKeptWhenThePersonCannotBeStored() {
        when(persons.insert(any())).thenThrow(new DataAccessResourceFailureException("database lost"));

        assertThatThrownBy(() -> service.register(new ClientRegistration(
                "CC-1", "Ana", "Gómez", LocalDate.of(1990, 5, 17), "ana@example.com", "s3cret-password")))
                .isInstanceOf(DataAccessResourceFailureException.class);

        assertThat(clients.findByEmail("ana@example.com")).isEmpty();
    }
}
