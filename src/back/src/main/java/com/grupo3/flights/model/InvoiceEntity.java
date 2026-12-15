package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A row of the Factura table.
 *
 * @param id null until the invoice is stored
 */
public record InvoiceEntity(Integer id, BigDecimal price, LocalDateTime purchasedAt, String paymentMethod,
        int clientId) {
}
