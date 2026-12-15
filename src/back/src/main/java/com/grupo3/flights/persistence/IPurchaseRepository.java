package com.grupo3.flights.persistence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.grupo3.flights.model.ClientFlightRowEntity;
import com.grupo3.flights.model.FlightSaleEntity;
import com.grupo3.flights.model.FrequentDestinationEntity;
import com.grupo3.flights.model.InvoiceEntity;
import com.grupo3.flights.model.PurchaseSummaryEntity;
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

    /**
     * Locks a ticket of a client until the end of the transaction.
     *
     * @return the id of its invoice, or empty if the client has no such ticket
     */
    Optional<Integer> lockTicket(int ticketId, int clientId);

    /** Departure of each flight of a ticket, delay included. */
    List<LocalDateTime> findDepartures(int ticketId);

    void deleteSegments(int ticketId);

    void deleteTicket(int ticketId);

    void deleteInvoice(int invoiceId);

    /**
     * Rows of the flights bought by a client, ordered by ticket, then segment and bag. Segments are
     * stored in travel order, which a delay does not change.
     */
    List<ClientFlightRowEntity> findFlightsByClient(int clientId);

    /** Number and amounts of the tickets of a client. */
    PurchaseSummaryEntity summarize(int clientId);

    /**
     * Airports where at least two tickets of a client end, most visited first. A ticket ends where
     * its last segment lands, so connections are not counted.
     */
    List<FrequentDestinationEntity> findFrequentDestinations(int clientId);
}
