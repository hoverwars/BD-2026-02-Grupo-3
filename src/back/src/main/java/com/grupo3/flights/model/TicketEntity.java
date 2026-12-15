package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A row of the Boleto table.
 *
 * @param id null until the ticket is stored
 */
public record TicketEntity(Integer id, LocalDateTime purchasedAt, BigDecimal price, int clientId, int invoiceId) {
}
