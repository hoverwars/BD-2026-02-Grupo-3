package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** The invoice and ticket created by a purchase. */
public record PurchaseReceipt(
        int invoiceId,
        int ticketId,
        LocalDateTime purchasedAt,
        BigDecimal total,
        String paymentMethod,
        String seat,
        String travelClass,
        int luggageCount,
        FlightDetails flight) {
}
