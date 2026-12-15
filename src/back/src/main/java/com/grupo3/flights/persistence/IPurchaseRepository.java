package com.grupo3.flights.persistence;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.grupo3.flights.model.ClientFlightRowEntity;
import com.grupo3.flights.model.FlightSaleEntity;
import com.grupo3.flights.model.InvoiceEntity;
import com.grupo3.flights.model.SegmentEntity;
import com.grupo3.flights.model.TicketEntity;

public interface IPurchaseRepository {

    /**
     * Reads a flight and locks it until the end of the transaction, so that its seats are sold by
     * one purchase at a time.
     */
    Optional<FlightSaleEntity> lockFlight(int flightId);

    Set<String> findTakenSeats(int flightId);

    /** Stores a new invoice and returns the generated id. */
    int insertInvoice(InvoiceEntity invoice);

    /** Stores a new ticket and returns the generated id. */
    int insertTicket(TicketEntity ticket);

    void insertSegment(SegmentEntity segment);

    /** Rows of the flights bought by a client, ordered by departure, then segment and bag. */
    List<ClientFlightRowEntity> findFlightsByClient(int clientId);
}
