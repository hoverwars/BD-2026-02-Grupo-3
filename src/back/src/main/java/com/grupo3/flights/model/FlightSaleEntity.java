package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * What a sale needs to know about a row of the Vuelo table.
 *
 * @param departureTime actual departure, delay included
 * @param capacity      number of seats of the aircraft
 */
public record FlightSaleEntity(
        int id,
        String status,
        LocalDate date,
        LocalTime departureTime,
        BigDecimal price,
        int capacity) {
}
