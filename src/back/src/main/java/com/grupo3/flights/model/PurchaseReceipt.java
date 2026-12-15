package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** The invoice and ticket created by a purchase. */
public record PurchaseReceipt(
        int invoiceId,
        int ticketId,
        LocalDateTime purchasedAt,
        BigDecimal total,
        String paymentMethod,
        String travelClass,
        int luggageCount,
        List<BookedFlight> flights) {
}
