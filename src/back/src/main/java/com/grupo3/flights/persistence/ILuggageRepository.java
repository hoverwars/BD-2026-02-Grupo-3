package com.grupo3.flights.persistence;

import com.grupo3.flights.model.LuggageRequest;

public interface ILuggageRepository {

    void insert(
            String luggageNumber,
            int ticketId,
            LuggageRequest luggage
    );

    void deleteByTicket(int ticketId);
}