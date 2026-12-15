package com.grupo3.flights.service;

import com.grupo3.flights.model.ClientFlights;
import com.grupo3.flights.model.PurchaseReceipt;
import com.grupo3.flights.model.PurchaseRequest;

public interface IPurchaseService {

    /**
     * Pays for a flight and creates the invoice and ticket, all or nothing.
     *
     * @throws BusinessException if nothing was bought
     */
    PurchaseReceipt purchase(int clientId, PurchaseRequest request);

    /** The flights bought by a client, with boarding details and luggage. */
    ClientFlights findFlights(int clientId);
}
