package com.grupo3.flights.model;

import java.util.List;

/**
 * Purchase of one ticket, not validated yet. The price is not part of it: the flights have it.
 *
 * @param flightIds the flights of the journey, in travel order
 */
public record PurchaseRequest(List<Integer> flightIds, PaymentRequest payment, List<LuggageRequest> luggage) {
}
