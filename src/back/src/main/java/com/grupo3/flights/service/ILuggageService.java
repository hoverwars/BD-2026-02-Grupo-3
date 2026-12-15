package com.grupo3.flights.service;

import java.util.List;

import com.grupo3.flights.model.LuggageRequest;

public interface ILuggageService {

    void addToTicket(
            int ticketId,
            List<LuggageRequest> luggage
    );

    void removeFromTicket(int ticketId);
}