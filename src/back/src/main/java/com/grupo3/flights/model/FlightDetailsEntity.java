package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** A flight joined with its route, company and airports, as read from the database. */
public record FlightDetailsEntity(
        int id,
        String routeNumber,
        LocalDate date,
        LocalTime departureTime,
        LocalTime scheduledDepartureTime,
        LocalTime arrivalTime,
        LocalTime scheduledArrivalTime,
        BigDecimal price,
        String status,
        String company,
        String originCode,
        String originCity,
        String destinationCode,
        String destinationCity) {
}
