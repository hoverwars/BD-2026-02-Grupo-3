package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * A journey from one airport to another: one flight, or several connecting ones.
 *
 * @param flights in travel order
 * @param price   sum of the prices of the flights
 */
public record Itinerary(List<FlightDetails> flights, BigDecimal price) {
}
