package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** A row of the view vista_vuelos_cliente: one segment and one bag, null bag fields without luggage. */
public record ClientFlightRowEntity(
        int ticketId,
        int invoiceId,
        LocalDateTime purchasedAt,
        BigDecimal price,
        int segmentId,
        String seat,
        String travelClass,
        int flightId,
        String status,
        LocalDate date,
        LocalTime departureTime,
        LocalTime scheduledDepartureTime,
        LocalTime arrivalTime,
        LocalTime scheduledArrivalTime,
        String routeNumber,
        String company,
        String originCode,
        String originAirport,
        String originCity,
        String departureTerminal,
        String departureGate,
        String destinationCode,
        String destinationAirport,
        String destinationCity,
        String arrivalTerminal,
        String arrivalGate,
        String luggageNumber,
        String luggageType,
        BigDecimal weight,
        BigDecimal length,
        BigDecimal width,
        BigDecimal height) {
}
