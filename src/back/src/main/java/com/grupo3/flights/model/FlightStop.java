package com.grupo3.flights.model;

/** Where a flight is boarded or left. */
public record FlightStop(
        String airportCode,
        String airport,
        String city,
        String terminal,
        String gate) {
}
