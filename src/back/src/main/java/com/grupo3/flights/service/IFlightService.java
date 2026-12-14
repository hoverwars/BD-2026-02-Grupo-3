package com.grupo3.flights.service;

import java.util.List;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightDetails;
import com.grupo3.flights.model.FlightSearchResult;

public interface IFlightService {

    List<Airport> findAirports();

    /** @throws BusinessException if there is no such flight */
    FlightDetails findById(int flightId);

    List<FlightSearchResult> search(
            String origin,
            String destination,
            String date,
            String maxPrice
    );
}