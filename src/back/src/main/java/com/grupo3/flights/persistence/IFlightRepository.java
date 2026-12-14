package com.grupo3.flights.persistence;

import java.util.List;
import java.util.Optional;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightDetailsEntity;
import com.grupo3.flights.model.FlightSearchCriteria;
import com.grupo3.flights.model.FlightSearchResult;

public interface IFlightRepository {

    List<Airport> findAirports();

    Optional<FlightDetailsEntity> findById(int flightId);

    List<FlightSearchResult> search(
            FlightSearchCriteria criteria
    );
}