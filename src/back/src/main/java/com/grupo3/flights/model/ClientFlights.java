package com.grupo3.flights.model;

import java.util.List;

/** Flights of a client: upcoming ones soonest first, past ones latest first. */
public record ClientFlights(
        List<ClientFlight> upcoming,
        List<ClientFlight> past) {
}
