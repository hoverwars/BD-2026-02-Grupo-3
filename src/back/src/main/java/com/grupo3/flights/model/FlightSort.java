package com.grupo3.flights.model;

/** Order of the results of a flight search, chosen by the client. */
public enum FlightSort {
    /** Cheapest first. */
    PRICE,
    /** Earliest departure first. */
    DEPARTURE,
    /** Latest departure first. */
    DEPARTURE_DESC
}
