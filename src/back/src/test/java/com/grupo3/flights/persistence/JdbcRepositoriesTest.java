package com.grupo3.flights.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import com.grupo3.flights.model.FlightSort;
import com.grupo3.flights.model.FlightSearchCriteria;
import java.util.List;
import java.time.LocalDateTime;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;
import com.grupo3.flights.model.ClientEntity;
import com.grupo3.flights.model.ClientProfileEntity;
import com.grupo3.flights.model.PersonEntity;

/** Runs on the embedded database; each test is rolled back. */
@SpringBootTest
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class JdbcRepositoriesTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 5, 17);

    @Autowired
    private IClientRepository clients;

    @Autowired
    private IPersonRepository persons;

    @Autowired
    private IFlightRepository flights;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void dailyPricesKeepTheCheapestDirectFlightOnSaleOfEachDay() {
        LocalDate tomorrow = jdbc.sql("SELECT CURRENT_DATE + INTERVAL 1 DAY").query(LocalDate.class).single();
        // Three routes fly from Bogota to Medellin; the cheapest one is cancelled.
        price("AN001", 100000);
        price("AN003", 200000);
        price("AN004", 300000);
        jdbc.sql("UPDATE Vuelo SET estado = 'Cancelado' WHERE ruta = 'AN001' AND fecha = :date")
                .param("date", tomorrow).update();

        assertThat(flights.findDailyPrices("BOG", "MDE", tomorrow, tomorrow.plusDays(1), tomorrow.atStartOfDay()))
                .hasSize(2)
                .first()
                .satisfies(day -> {
                    assertThat(day.date()).isEqualTo(tomorrow);
                    assertThat(day.lowestPrice()).isEqualByComparingTo("200000");
                    assertThat(day.flights()).isEqualTo(2);
                });
    }

    @Test
    void departedFlightsAreNeitherListedNorPriced() {
        LocalDate tomorrow = jdbc.sql("SELECT CURRENT_DATE + INTERVAL 1 DAY").query(LocalDate.class).single();
        LocalDateTime noon = tomorrow.atTime(12, 0);
        jdbc.sql("UPDATE Vuelo SET estado = 'Cancelado' WHERE fecha = :date").param("date", tomorrow).update();
        departAt("AN001", tomorrow, "11:59:59");
        departAt("AN003", tomorrow, "12:00:00");
        departAt("AN004", tomorrow, "12:00:01");
        price("AN004", 300000);

        var criteria = new FlightSearchCriteria("BOG", "MDE", tomorrow, null, FlightSort.PRICE);
        int later = jdbc.sql("SELECT idVuelo FROM Vuelo WHERE ruta = 'AN004' AND fecha = :date")
                .param("date", tomorrow).query(Integer.class).single();

        assertThat(flights.searchItineraries(criteria, Duration.ofMinutes(45), noon))
                .containsExactly(List.of(later));
        assertThat(flights.findDailyPrices("BOG", "MDE", tomorrow, tomorrow, noon))
                .singleElement()
                .satisfies(day -> {
                    assertThat(day.lowestPrice()).isEqualByComparingTo("300000");
                    assertThat(day.flights()).isEqualTo(1);
                });
    }

    private void departAt(String route, LocalDate date, String time) {
        jdbc.sql("""
                UPDATE Vuelo SET estado = 'Programado', salidaReal = :time
                WHERE ruta = :route AND fecha = :date
                """)
                .param("time", time).param("route", route).param("date", date).update();
    }

    private void price(String route, int price) {
        jdbc.sql("UPDATE Vuelo SET precio = :price WHERE ruta = :route")
                .param("price", price).param("route", route).update();
    }

    private static ClientEntity client(String email) {
        return new ClientEntity(null, BIRTH_DATE, email, "hash");
    }

    @Test
    void insertedClientIsFoundByEmail() {
        int id = clients.insert(client("ana@example.com"));

        assertThat(clients.findByEmail("ana@example.com"))
                .contains(new ClientEntity(id, BIRTH_DATE, "ana@example.com", "hash"));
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
        persons.insert(new PersonEntity(null, "CC-1", "Ana", "Gómez", clientId));

        assertThat(clients.findProfileById(clientId))
                .contains(new ClientProfileEntity(clientId, "ana@example.com", "Ana", "Gómez"));
        assertThat(clients.findProfileById(clientId + 1)).isEmpty();
    }

    @Test
    void insertedPersonIsFoundByDocumentNumber() {
        int id = persons.insert(new PersonEntity(null, "CC-1", "Ana", "Gómez", null));

        assertThat(persons.findByDocumentNumber("CC-1"))
                .contains(new PersonEntity(id, "CC-1", "Ana", "Gómez", null));
        assertThat(persons.findByDocumentNumber("CC-2")).isEmpty();
    }

    @Test
    void documentNumberIsUnique() {
        persons.insert(new PersonEntity(null, "CC-1", "Ana", "Gómez", null));

        assertThatThrownBy(() -> persons.insert(new PersonEntity(null, "CC-1", "Luis", "Rojas", null)))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void clientAccountIsLinkedOnlyOnce() {
        int personId = persons.insert(new PersonEntity(null, "CC-1", "Ana", "Gómez", null));
        int first = clients.insert(client("ana@example.com"));
        int second = clients.insert(client("other@example.com"));

        assertThat(persons.linkClient(personId, first)).isTrue();
        assertThat(persons.linkClient(personId, second)).isFalse();
        assertThat(persons.findByDocumentNumber("CC-1")).get()
                .extracting(PersonEntity::clientId).isEqualTo(first);
    }
}
