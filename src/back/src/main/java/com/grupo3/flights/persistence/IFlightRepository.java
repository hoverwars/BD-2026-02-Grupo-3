package com.grupo3.flights.persistence;

import java.time.Duration;
import java.util.Collection;
import java.util.List;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightDetailsEntity;
import com.grupo3.flights.model.FlightSearchCriteria;

public interface IFlightRepository {

    List<Airport> findAirports();

    /** The flights that exist among these ids, in no particular order. */
    List<FlightDetailsEntity> findByIds(Collection<Integer> flightIds);

    /**
     * Journeys on sale with at most two connections, cheapest first.
     *
     * @return the flight ids of each journey, in travel order
     */
    List<List<Integer>> searchItineraries(FlightSearchCriteria criteria, Duration minLayover);
}
