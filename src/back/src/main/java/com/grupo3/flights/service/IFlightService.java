package com.grupo3.flights.service;

import java.util.List;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.DailyPrice;
import com.grupo3.flights.model.Itinerary;

public interface IFlightService {

    List<Airport> findAirports();

    /**
     * The journey made of these flights, in travel order.
     *
     * @throws BusinessException if a flight does not exist or they do not connect
     */
    Itinerary findItinerary(List<Integer> flightIds);

    /**
     * Direct and connecting journeys between two airports that have not departed yet.
     *
     * @param sort "price" (the default), "departure" or "departureDesc"
     */
    List<Itinerary> search(
            String origin,
            String destination,
            String date,
            String maxPrice,
            String sort
    );

    /** Cheapest direct flight of each of the 14 days starting on a date. */
    List<DailyPrice> findDailyPrices(String origin, String destination, String date);
}
