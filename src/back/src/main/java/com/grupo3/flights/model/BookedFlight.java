package com.grupo3.flights.model;

/** A flight of a ticket just bought, with the seat held on it. */
public record BookedFlight(FlightDetails flight, String seat) {
}
