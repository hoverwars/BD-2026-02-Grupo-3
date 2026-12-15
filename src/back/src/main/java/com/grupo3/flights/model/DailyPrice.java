package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The cheapest direct flight of one day, and how many direct flights there are. */
public record DailyPrice(LocalDate date, BigDecimal lowestPrice, int flights) {
}
