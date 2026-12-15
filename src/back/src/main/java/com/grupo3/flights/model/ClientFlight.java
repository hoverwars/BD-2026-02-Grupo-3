package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** A flight bought by a client. */
public record ClientFlight(
        int ticketId,
        int invoiceId,
        LocalDateTime purchasedAt,
        BigDecimal price,
        String seat,
        String travelClass,
        int flightId,
        String routeNumber,
        String company,
        String status,
        LocalDate date,
        LocalTime departureTime,
        LocalTime scheduledDepartureTime,
        LocalTime arrivalTime,
        LocalTime scheduledArrivalTime,
        FlightStop departure,
        FlightStop arrival,
        List<Luggage> luggage) {
}
