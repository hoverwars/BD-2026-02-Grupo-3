package com.grupo3.flights.model;

import java.util.List;

/** Purchase of one ticket, not validated yet. The price is not part of it: the flight has it. */
public record PurchaseRequest(Integer flightId, PaymentRequest payment, List<LuggageRequest> luggage) {
}
