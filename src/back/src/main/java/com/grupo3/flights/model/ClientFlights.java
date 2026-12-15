package com.grupo3.flights.model;

import java.util.List;

/** Tickets of a client: upcoming ones soonest first, past ones latest first. */
public record ClientFlights(
        List<ClientTicket> upcoming,
        List<ClientTicket> past) {
}
