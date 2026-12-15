package com.grupo3.flights.persistence;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.grupo3.flights.model.ClientFlightRowEntity;
import com.grupo3.flights.model.FlightSaleEntity;
import com.grupo3.flights.model.FrequentDestinationEntity;
import com.grupo3.flights.model.InvoiceEntity;
import com.grupo3.flights.model.PurchaseSummaryEntity;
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

    @Override
    public Optional<Integer> lockTicket(int ticketId, int clientId) {
        return jdbc.sql("""
                SELECT factura
                FROM Boleto
                WHERE idBoleto = :ticketId AND cliente = :clientId
                FOR UPDATE
                """)
                .param("ticketId", ticketId)
                .param("clientId", clientId)
                .query(Integer.class)
                .optional();
    }

    @Override
    public List<LocalDateTime> findDepartures(int ticketId) {
        return jdbc.sql("""
                SELECT v.fecha, v.salidaReal
                FROM Trayecto t
                JOIN Vuelo v ON v.idVuelo = t.trayecto
                WHERE t.boleto = :ticketId
                """)
                .param("ticketId", ticketId)
                .query((rs, rowNum) -> LocalDateTime.of(
                        rs.getObject("fecha", LocalDate.class),
                        rs.getObject("salidaReal", LocalTime.class)))
                .list();
    }

    @Override
    public void deleteSegments(int ticketId) {
        jdbc.sql("DELETE FROM Trayecto WHERE boleto = :ticketId")
                .param("ticketId", ticketId)
                .update();
    }

    @Override
    public void deleteTicket(int ticketId) {
        jdbc.sql("DELETE FROM Boleto WHERE idBoleto = :ticketId")
                .param("ticketId", ticketId)
                .update();
    }

    @Override
    public void deleteInvoice(int invoiceId) {
        jdbc.sql("DELETE FROM Factura WHERE idFactura = :invoiceId")
                .param("invoiceId", invoiceId)
                .update();
    }

    @Override
    public List<ClientFlightRowEntity> findFlightsByClient(int clientId) {
        return jdbc.sql("""
                SELECT *
                FROM vista_vuelos_cliente
                WHERE idCliente = :clientId
                ORDER BY idBoleto, idTrayecto, numeroMaleta
                """)
                .param("clientId", clientId)
                .query((rs, rowNum) -> new ClientFlightRowEntity(
                        rs.getInt("idBoleto"),
                        rs.getInt("idFactura"),
                        rs.getObject("fechaCompra", LocalDateTime.class),
                        rs.getBigDecimal("precio"),
                        rs.getInt("idTrayecto"),
                        rs.getString("asiento"),
                        rs.getString("clase"),
                        rs.getInt("idVuelo"),
                        rs.getString("estado"),
                        rs.getObject("fecha", LocalDate.class),
                        rs.getObject("salida", LocalTime.class),
                        rs.getObject("salidaPlaneada", LocalTime.class),
                        rs.getObject("llegada", LocalTime.class),
                        rs.getObject("llegadaPlaneada", LocalTime.class),
                        rs.getString("numeroRuta"),
                        rs.getString("compania"),
                        rs.getString("origen"),
                        rs.getString("aeropuertoOrigen"),
                        rs.getString("ciudadOrigen"),
                        rs.getString("terminalSalida"),
                        rs.getString("puertaSalida"),
                        rs.getString("destino"),
                        rs.getString("aeropuertoDestino"),
                        rs.getString("ciudadDestino"),
                        rs.getString("terminalLlegada"),
                        rs.getString("puertaLlegada"),
                        rs.getString("numeroMaleta"),
                        rs.getString("tipoMaleta"),
                        rs.getBigDecimal("peso"),
                        rs.getBigDecimal("largo"),
                        rs.getBigDecimal("ancho"),
                        rs.getBigDecimal("altura")))
                .list();
    }

    @Override
    public PurchaseSummaryEntity summarize(int clientId) {
        return jdbc.sql("""
                SELECT COUNT(*) AS boletos,
                       COALESCE(SUM(precio), 0) AS total,
                       COALESCE(ROUND(AVG(precio)), 0) AS promedio,
                       COALESCE(MAX(precio), 0) AS maximo
                FROM Boleto
                WHERE cliente = :clientId
                """)
                .param("clientId", clientId)
                .query((rs, rowNum) -> new PurchaseSummaryEntity(
                        rs.getInt("boletos"),
                        rs.getBigDecimal("total"),
                        rs.getBigDecimal("promedio"),
                        rs.getBigDecimal("maximo")))
                .single();
    }

    @Override
    public List<FrequentDestinationEntity> findFrequentDestinations(int clientId) {
        // Segments are inserted in travel order: the highest id is the last flight of the ticket.
        return jdbc.sql("""
                SELECT a.codigo_IATA, a.ciudad, COUNT(*) AS visitas
                FROM Boleto b
                JOIN Trayecto t ON t.idTrayecto = (SELECT MAX(u.idTrayecto)
                                                   FROM Trayecto u
                                                   WHERE u.boleto = b.idBoleto)
                JOIN Vuelo v ON v.idVuelo = t.trayecto
                JOIN Ruta r ON r.numeroRuta = v.ruta
                JOIN Aeropuerto a ON a.codigo_IATA = r.aeropuertaLlegada
                WHERE b.cliente = :clientId
                GROUP BY a.codigo_IATA, a.ciudad
                HAVING COUNT(*) >= 2
                ORDER BY visitas DESC, a.ciudad
                """)
                .param("clientId", clientId)
                .query((rs, rowNum) -> new FrequentDestinationEntity(
                        rs.getString("codigo_IATA"),
                        rs.getString("ciudad"),
                        rs.getInt("visitas")))
                .list();
    }
}
