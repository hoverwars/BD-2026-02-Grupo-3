package com.grupo3.flights.model;

/**
 * A row of the Trayecto table: the seat a ticket holds on a flight.
 *
 * @param id null until the segment is stored
 */
public record SegmentEntity(Integer id, String seat, String status, String travelClass, int ticketId, int flightId) {
}
