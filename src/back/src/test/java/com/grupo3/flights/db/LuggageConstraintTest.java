package com.grupo3.flights.db;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.model.LuggageRequest;
import com.grupo3.flights.service.BusinessException;
import com.grupo3.flights.service.ILuggageService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(EmbeddedDatabaseConfig.class)
@Transactional
class LuggageConstraintTest {

    private static final int TICKET_ID = 900001;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private ILuggageService luggageService;

    @BeforeEach
    void createTicket() {

        jdbc.sql("""
                INSERT INTO Cliente
                    (fecha_nacimiento, correo, contrasena)
                VALUES
                    ('2000-01-01',
                     'luggage-test@example.com',
                     'test-password-hash')
                """).update();

        int clientId = jdbc.sql("""
                SELECT idCliente
                FROM Cliente
                WHERE correo = 'luggage-test@example.com'
                """).query(Integer.class).single();

        jdbc.sql("""
                INSERT INTO Factura
                    (idFactura, precio, fechaCompra,
                     metodoPago, cliente)
                VALUES
                    (:id, 200000, NOW(),
                     'Tarjeta', :clientId)
                """)
                .param("id", TICKET_ID)
                .param("clientId", clientId)
                .update();

        jdbc.sql("""
                INSERT INTO Boleto
                    (idBoleto, fechaCompra, precio,
                     cliente, factura)
                VALUES
                    (:id, NOW(), 200000,
                     :clientId, :id)
                """)
                .param("id", TICKET_ID)
                .param("clientId", clientId)
                .update();
    }

    @Test
    void acceptsCabinLuggageAtLimits() {

        insert("M1", "cabina", 10, 55, 35, 25);

        assertThat(countLuggage()).isEqualTo(1);
    }

    @Test
    void acceptsHoldLuggageAtLimits() {

        insert("M1", "bodega", 23, 78, 50, 30);

        assertThat(countLuggage()).isEqualTo(1);
    }

    @Test
    void rejectsUnknownLuggageType() {

        assertRejected("otro", 5, 20, 20, 20);
    }

    @Test
    void rejectsZeroWeight() {

        assertRejected("cabina", 0, 50, 30, 20);
    }

    @Test
    void rejectsNegativeDimensions() {

        assertRejected("cabina", 5, -10, 30, 20);
    }

    @Test
    void rejectsOversizedCabinLuggage() {

        assertRejected("cabina", 8, 56, 35, 25);
    }

    @Test
    void rejectsOverweightCabinLuggage() {

        assertRejected("cabina", 11, 55, 35, 25);
    }

    @Test
    void rejectsOversizedHoldLuggage() {

        assertRejected("bodega", 20, 79, 50, 30);
    }

    @Test
    void rejectsOverweightHoldLuggage() {

        assertRejected("bodega", 24, 78, 50, 30);
    }

    @Test
    void rejectsInvalidUpdate() {

        insert("M1", "cabina", 8, 50, 30, 20);

        assertThatThrownBy(() ->
                jdbc.sql("""
                        UPDATE Maleta
                        SET peso = 15
                        WHERE numeroMaleta = 'M1'
                        """).update()
        )
                .isInstanceOf(DataAccessException.class)
                .hasStackTraceContaining("chk_maleta");
    }

    @Test
    void serviceAddsMultipleLuggageItems() {

        luggageService.addToTicket(
                TICKET_ID,
                List.of(
                        request("cabina", 8, 50, 30, 20),
                        request("bodega", 20, 70, 45, 30)
                )
        );

        assertThat(countLuggage()).isEqualTo(2);
    }

    @Test
    void serviceRejectsInvalidLuggageBeforeInserting() {

        assertThatThrownBy(() ->
                luggageService.addToTicket(
                        TICKET_ID,
                        List.of(
                                request("cabina", 8, 50, 30, 20),
                                request("cabina", 15, 50, 30, 20)
                        )
                )
        )
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("INVALID_LUGGAGE");

        assertThat(countLuggage()).isZero();
    }

    private void assertRejected(
            String type,
            int weight,
            int length,
            int width,
            int height) {

        assertThatThrownBy(() ->
                insert("M1", type, weight,
                        length, width, height)
        )
                .isInstanceOf(DataAccessException.class)
                .hasStackTraceContaining("chk_maleta");
    }

    private void insert(
            String number,
            String type,
            int weight,
            int length,
            int width,
            int height) {

        jdbc.sql("""
                INSERT INTO Maleta
                    (numeroMaleta, tipo, peso,
                     largo, ancho, altura, boleto)
                VALUES
                    (:number, :type, :weight,
                     :length, :width, :height, :ticketId)
                """)
                .param("number", number)
                .param("type", type)
                .param("weight", weight)
                .param("length", length)
                .param("width", width)
                .param("height", height)
                .param("ticketId", TICKET_ID)
                .update();
    }

    private int countLuggage() {

        return jdbc.sql("""
                SELECT COUNT(*)
                FROM Maleta
                WHERE boleto = :ticketId
                """)
                .param("ticketId", TICKET_ID)
                .query(Integer.class)
                .single();
    }

    private LuggageRequest request(
            String type,
            int weight,
            int length,
            int width,
            int height) {

        return new LuggageRequest(
                type,
                BigDecimal.valueOf(weight),
                BigDecimal.valueOf(length),
                BigDecimal.valueOf(width),
                BigDecimal.valueOf(height)
        );
    }
}