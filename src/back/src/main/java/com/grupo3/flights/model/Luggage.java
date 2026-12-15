package com.grupo3.flights.model;

import java.math.BigDecimal;

/** A bag of a bought ticket, in kilograms and centimetres. */
public record Luggage(
        String number,
        String type,
        BigDecimal weight,
        BigDecimal length,
        BigDecimal width,
        BigDecimal height) {
}
