package com.grupo3.flights.persistence;

import java.util.List;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightSearchCriteria;
import com.grupo3.flights.model.FlightSearchResult;

public interface IFlightRepository {

    List<Airport> findAirports();

    List<FlightSearchResult> search(
            FlightSearchCriteria criteria
    );
}