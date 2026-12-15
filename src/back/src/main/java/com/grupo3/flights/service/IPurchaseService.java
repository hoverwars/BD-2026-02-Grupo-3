package com.grupo3.flights.service;

import com.grupo3.flights.model.ClientFlights;
import com.grupo3.flights.model.PurchaseReceipt;
import com.grupo3.flights.model.PurchaseRequest;

public interface IPurchaseService {

    /**
     * Pays for one or several connecting flights and creates the invoice and ticket, all or nothing.
     *
     * @throws BusinessException if nothing was bought
     */
    PurchaseReceipt purchase(int clientId, PurchaseRequest request);

    /**
     * Cancels a ticket of a client, deleting its luggage, segments, ticket and invoice, all or
     * nothing. The seats become free again.
     *
     * @throws BusinessException if nothing was cancelled
     */
    void cancel(int clientId, int ticketId);

    /** The flights bought by a client, with boarding details and luggage. */
    ClientFlights findFlights(int clientId);
}
