package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** One flight, as shown when buying it. */
public record FlightDetails(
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
