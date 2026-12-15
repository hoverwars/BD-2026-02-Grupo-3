package com.grupo3.flights.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.grupo3.flights.db.EmbeddedDatabaseConfig;
import com.grupo3.flights.model.LuggageRequest;
import com.grupo3.flights.model.PaymentRequest;
import com.grupo3.flights.model.PurchaseReceipt;
import com.grupo3.flights.model.PurchaseRequest;
import com.grupo3.flights.persistence.ILuggageRepository;

/** Not transactional: what matters here is what the purchase itself commits or rolls back. */
@SpringBootTest
@Import(EmbeddedDatabaseConfig.class)
class PurchaseServiceTest {

    private static final String ACCEPTED_CARD = "4242 4242 4242 4242";
    private static final String DECLINED_CARD = "4000 0000 0000 0002";
    private static final LuggageRequest CABIN_BAG = luggage(8);

    @Autowired
    private IPurchaseService service;

    @Autowired
    private JdbcClient jdbc;

    @MockitoSpyBean
    private ILuggageRepository luggageRepository;

    private int clientId;
    private int flightId;

    @BeforeEach
    void createClient() {
        jdbc.sql("""
                INSERT INTO Cliente (fecha_nacimiento, correo, contrasena)
                VALUES ('2000-01-01', 'buyer@example.com', 'hash')
                """).update();
        clientId = jdbc.sql("SELECT idCliente FROM Cliente WHERE correo = 'buyer@example.com'")
                .query(Integer.class).single();
        flightId = jdbc.sql("SELECT MIN(idVuelo) FROM Vuelo WHERE fecha = CURRENT_DATE + INTERVAL 1 DAY")
                .query(Integer.class).single();
    }

    @AfterEach
    void deletePurchases() {
        for (String table : List.of("Maleta", "Trayecto", "Boleto", "Factura")) {
            jdbc.sql("DELETE FROM " + table).update();
        }
        jdbc.sql("DELETE FROM Cliente WHERE idCliente = :id").param("id", clientId).update();
    }

    @Test
    void writesInvoiceTicketSeatAndLuggage() {
        PurchaseReceipt receipt = buy(ACCEPTED_CARD, List.of(CABIN_BAG));

        assertThat(receipt.seat()).isEqualTo("1A");
        assertThat(receipt.total()).isEqualByComparingTo(receipt.flight().price());
        assertThat(jdbc.sql("""
                SELECT COUNT(*) FROM Factura f
                JOIN Boleto b ON b.factura = f.idFactura AND b.cliente = f.cliente
                JOIN Trayecto t ON t.boleto = b.idBoleto
                JOIN Maleta m ON m.boleto = b.idBoleto
                JOIN Vuelo v ON v.idVuelo = t.trayecto
                WHERE f.idFactura = :invoice AND b.idBoleto = :ticket AND v.idVuelo = :flight
                  AND f.cliente = :client AND f.precio = v.precio AND b.precio = v.precio
                  AND f.metodoPago = 'TARJETA_CREDITO'
                  AND t.asiento = '1A' AND t.estado = 'Confirmado' AND t.clase = 'Economica'
                """)
                .param("invoice", receipt.invoiceId())
                .param("ticket", receipt.ticketId())
                .param("flight", flightId)
                .param("client", clientId)
                .query(Integer.class).single()).isEqualTo(1);
    }

    @Test
    void givesTheNextSeatToTheNextTicket() {
        buy(ACCEPTED_CARD, List.of());

        assertThat(buy(ACCEPTED_CARD, List.of()).seat()).isEqualTo("1B");
    }

    @Test
    void aDeclinedPaymentLeavesNothing() {
        assertRejected(ErrorCode.PAYMENT_DECLINED, () -> buy(DECLINED_CARD, List.of(CABIN_BAG)));

        assertNothingWritten();
    }

    @Test
    void invalidLuggageLeavesNothing() {
        assertRejected(ErrorCode.INVALID_LUGGAGE, () -> buy(ACCEPTED_CARD, List.of(CABIN_BAG, luggage(15))));

        assertNothingWritten();
    }

    @Test
    void aFailingInsertLeavesNothing() {
        doThrow(new DataAccessResourceFailureException("database lost"))
                .when(luggageRepository).insert(any(), anyInt(), any());

        assertThatThrownBy(() -> buy(ACCEPTED_CARD, List.of(CABIN_BAG)))
                .isInstanceOf(DataAccessResourceFailureException.class);

        assertNothingWritten();
    }

    @Test
    void concurrentBuyersCannotShareTheLastSeat() throws Exception {
        int originalPlane = jdbc.sql("SELECT avion FROM Vuelo WHERE idVuelo = :id")
                .param("id", flightId).query(Integer.class).single();
        jdbc.sql("INSERT INTO ModeloAvion VALUES (900, 'One seat', 1, 100, 'Test')").update();
        jdbc.sql("INSERT INTO Avion VALUES (900, '2020-01-01', 900, 1)").update();
        jdbc.sql("UPDATE Vuelo SET avion = 900 WHERE idVuelo = :id").param("id", flightId).update();

        var executor = Executors.newFixedThreadPool(4);
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<PurchaseReceipt>> attempts = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                attempts.add(executor.submit(() -> {
                    start.await();
                    return buy(ACCEPTED_CARD, List.of());
                }));
            }
            start.countDown();

            int sold = 0;
            for (Future<PurchaseReceipt> attempt : attempts) {
                try {
                    attempt.get();
                    sold++;
                } catch (ExecutionException e) {
                    assertThat(e.getCause()).hasMessage(ErrorCode.FLIGHT_FULL.name());
                }
            }
            assertThat(sold).isEqualTo(1);
            assertThat(count("Factura")).isEqualTo(1);
        } finally {
            executor.shutdown();
            jdbc.sql("UPDATE Vuelo SET avion = :plane WHERE idVuelo = :id")
                    .param("plane", originalPlane).param("id", flightId).update();
            jdbc.sql("DELETE FROM Avion WHERE numAvion = 900").update();
            jdbc.sql("DELETE FROM ModeloAvion WHERE idModeloAvion = 900").update();
        }
    }

    private PurchaseReceipt buy(String card, List<LuggageRequest> luggage) {
        return service.purchase(clientId, new PurchaseRequest(flightId,
                new PaymentRequest("TARJETA_CREDITO", "Ana Gomez", card, "12/99", "123"), luggage));
    }

    private void assertRejected(ErrorCode code, Runnable purchase) {
        assertThatThrownBy(purchase::run)
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.code()).isEqualTo(code));
    }

    private void assertNothingWritten() {
        for (String table : List.of("Factura", "Boleto", "Trayecto", "Maleta")) {
            assertThat(count(table)).as(table).isZero();
        }
    }

    private int count(String table) {
        return jdbc.sql("SELECT COUNT(*) FROM " + table).query(Integer.class).single();
    }

    private static LuggageRequest luggage(int weight) {
        return new LuggageRequest("cabina", BigDecimal.valueOf(weight), BigDecimal.valueOf(50),
                BigDecimal.valueOf(30), BigDecimal.valueOf(20));
    }
}
