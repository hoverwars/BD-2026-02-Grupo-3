package com.grupo3.flights.persistence;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.grupo3.flights.model.FlightSaleEntity;
import com.grupo3.flights.model.InvoiceEntity;
import com.grupo3.flights.model.SegmentEntity;
import com.grupo3.flights.model.TicketEntity;

@Repository
public class JdbcPurchaseRepository implements IPurchaseRepository {

    private final JdbcClient jdbc;

    public JdbcPurchaseRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<FlightSaleEntity> lockFlight(int flightId) {
        // FOR UPDATE locks the flight only, not the rows read by the subquery.
        return jdbc.sql("""
                SELECT v.idVuelo, v.estado, v.fecha, v.salidaReal, v.precio,
                       (SELECT m.capacidad
                        FROM Avion a
                        JOIN ModeloAvion m ON m.idModeloAvion = a.modelo
                        WHERE a.numAvion = v.avion) AS capacidad
                FROM Vuelo v
                WHERE v.idVuelo = :flightId
                FOR UPDATE
                """)
                .param("flightId", flightId)
                .query((rs, rowNum) -> new FlightSaleEntity(
                        rs.getInt("idVuelo"),
                        rs.getString("estado"),
                        rs.getObject("fecha", LocalDate.class),
                        rs.getObject("salidaReal", LocalTime.class),
                        rs.getBigDecimal("precio"),
                        rs.getInt("capacidad")))
                .optional();
    }

    @Override
    public Set<String> findTakenSeats(int flightId) {
        return jdbc.sql("SELECT asiento FROM Trayecto WHERE trayecto = :flightId")
                .param("flightId", flightId)
                .query(String.class)
                .set();
    }

    @Override
    public int insertInvoice(InvoiceEntity invoice) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO Factura (precio, fechaCompra, metodoPago, cliente)
                VALUES (:price, :purchasedAt, :paymentMethod, :clientId)
                """)
                .param("price", invoice.price())
                .param("purchasedAt", invoice.purchasedAt())
                .param("paymentMethod", invoice.paymentMethod())
                .param("clientId", invoice.clientId())
                .update(keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public int insertTicket(TicketEntity ticket) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.sql("""
                INSERT INTO Boleto (fechaCompra, precio, cliente, factura)
                VALUES (:purchasedAt, :price, :clientId, :invoiceId)
                """)
                .param("purchasedAt", ticket.purchasedAt())
                .param("price", ticket.price())
                .param("clientId", ticket.clientId())
                .param("invoiceId", ticket.invoiceId())
                .update(keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).intValue();
    }

    @Override
    public void insertSegment(SegmentEntity segment) {
        jdbc.sql("""
                INSERT INTO Trayecto (asiento, estado, clase, boleto, trayecto)
                VALUES (:seat, :status, :travelClass, :ticketId, :flightId)
                """)
                .param("seat", segment.seat())
                .param("status", segment.status())
                .param("travelClass", segment.travelClass())
                .param("ticketId", segment.ticketId())
                .param("flightId", segment.flightId())
                .update();
    }
}
