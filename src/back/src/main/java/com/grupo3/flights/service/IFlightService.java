package com.grupo3.flights.service;

import java.util.List;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightSearchResult;

public interface IFlightService {

    List<Airport> findAirports();

    List<FlightSearchResult> search(
            String origin,
            String destination,
            String date,
            String maxPrice
    );
}