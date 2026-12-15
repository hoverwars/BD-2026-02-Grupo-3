package com.grupo3.flights.model;

import java.math.BigDecimal;

/** What a client has bought, in COP. */
public record PurchaseSummary(
        int tickets,
        BigDecimal totalSpent,
        BigDecimal averagePrice,
        BigDecimal highestPrice) {
}
