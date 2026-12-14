package com.grupo3.flights.model;

/**
 * Data typed in the fake payment form. It is never stored: only the method ends up in the invoice.
 *
 * @param method TARJETA_CREDITO or TARJETA_DEBITO
 * @param expiry MM/YY
 */
public record PaymentRequest(String method, String cardHolder, String cardNumber, String expiry, String cvv) {

    /** Keeps the card data out of the logs. */
    @Override
    public String toString() {
        return "PaymentRequest[method=" + method + "]";
    }
}
