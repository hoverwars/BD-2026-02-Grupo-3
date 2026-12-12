package com.grupo3.flights.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;
import com.grupo3.flights.model.Client;
import com.grupo3.flights.model.ClientProfile;
import com.grupo3.flights.model.Person;

/** Runs on the embedded database; each test is rolled back. */
@SpringBootTest
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class JdbcRepositoriesTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 5, 17);

    @Autowired
    private ClientRepository clients;

    @Autowired
    private PersonRepository persons;

    private static Client client(String email) {
        return new Client(null, BIRTH_DATE, email, "hash");
    }

    @Test
    void insertedClientIsFoundByEmail() {
        int id = clients.insert(client("ana@example.com"));

        assertThat(clients.findByEmail("ana@example.com"))
                .contains(new Client(id, BIRTH_DATE, "ana@example.com", "hash"));
        assertThat(clients.findByEmail("nobody@example.com")).isEmpty();
    }

    @Test
    void emailIsUnique() {
        clients.insert(client("ana@example.com"));

        assertThatThrownBy(() -> clients.insert(client("ana@example.com")))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void profileJoinsClientAndPerson() {
        int clientId = clients.insert(client("ana@example.com"));
        persons.insert(new Person(null, "CC-1", "Ana", "Gómez", clientId));

        assertThat(clients.findProfileById(clientId))
                .contains(new ClientProfile(clientId, "ana@example.com", "Ana", "Gómez"));
        assertThat(clients.findProfileById(clientId + 1)).isEmpty();
    }

    @Test
    void insertedPersonIsFoundByDocumentNumber() {
        int id = persons.insert(new Person(null, "CC-1", "Ana", "Gómez", null));

        assertThat(persons.findByDocumentNumber("CC-1"))
                .contains(new Person(id, "CC-1", "Ana", "Gómez", null));
        assertThat(persons.findByDocumentNumber("CC-2")).isEmpty();
    }

    @Test
    void documentNumberIsUnique() {
        persons.insert(new Person(null, "CC-1", "Ana", "Gómez", null));

        assertThatThrownBy(() -> persons.insert(new Person(null, "CC-1", "Luis", "Rojas", null)))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void clientAccountIsLinkedOnlyOnce() {
        int personId = persons.insert(new Person(null, "CC-1", "Ana", "Gómez", null));
        int first = clients.insert(client("ana@example.com"));
        int second = clients.insert(client("other@example.com"));

        assertThat(persons.linkClient(personId, first)).isTrue();
        assertThat(persons.linkClient(personId, second)).isFalse();
        assertThat(persons.findByDocumentNumber("CC-1")).get()
                .extracting(Person::clientId).isEqualTo(first);
    }
}
