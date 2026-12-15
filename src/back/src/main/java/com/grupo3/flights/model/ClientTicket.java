package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A ticket bought by a client.
 *
 * @param cancellable whether its first flight has yet to depart
 * @param flights     in travel order
 * @param luggage     checked through to the last airport
 */
public record ClientTicket(
        int ticketId,
        int invoiceId,
        LocalDateTime purchasedAt,
        BigDecimal price,
        String travelClass,
        boolean cancellable,
        List<ClientFlight> flights,
        List<Luggage> luggage) {
}
