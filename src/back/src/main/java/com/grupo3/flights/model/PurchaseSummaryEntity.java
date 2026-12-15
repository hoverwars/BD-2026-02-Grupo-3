package com.grupo3.flights.model;

import java.math.BigDecimal;

/** Aggregates of the Boleto rows of a client; the amounts are zero without tickets. */
public record PurchaseSummaryEntity(
        int tickets,
        BigDecimal totalSpent,
        BigDecimal averagePrice,
        BigDecimal highestPrice) {
}
