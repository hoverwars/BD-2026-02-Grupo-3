package com.grupo3.flights.model;

import java.time.LocalDate;
import java.time.LocalTime;

/** One of the flights of a ticket bought by a client. */
public record ClientFlight(
        int flightId,
        String routeNumber,
        String company,
        String status,
        LocalDate date,
        LocalTime departureTime,
        LocalTime scheduledDepartureTime,
        LocalTime arrivalTime,
        LocalTime scheduledArrivalTime,
        String seat,
        FlightStop departure,
        FlightStop arrival) {
}
