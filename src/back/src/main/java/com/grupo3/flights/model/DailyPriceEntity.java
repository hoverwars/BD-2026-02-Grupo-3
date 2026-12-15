package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The direct flights of one day between two airports, grouped. */
public record DailyPriceEntity(LocalDate date, BigDecimal lowestPrice, int flights) {
}
