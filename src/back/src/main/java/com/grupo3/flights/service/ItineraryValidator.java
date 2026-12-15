package com.grupo3.flights.service;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.grupo3.flights.model.FlightDetails;

/** Rules of a journey made of connecting flights. */
public final class ItineraryValidator {

    /** Two connections at most. */
    public static final int MAX_FLIGHTS = 3;

    /** Shortest time between an arrival and the next departure. */
    public static final Duration MIN_LAYOVER = Duration.ofMinutes(45);

    private ItineraryValidator() {
    }

    static void validateFlightIds(List<Integer> flightIds, String field) {
        if (flightIds == null || flightIds.isEmpty() || flightIds.stream().anyMatch(Objects::isNull)) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, field);
        }
        if (flightIds.size() > MAX_FLIGHTS) {
            throw new BusinessException(ErrorCode.INVALID_ITINERARY, field);
        }
    }

    /**
     * Each flight must leave on the same day from where the previous one landed, late enough to be
     * caught, delays included. An airport is visited once.
     */
    static void validateConnections(List<FlightDetails> flights) {
        Set<String> visited = new HashSet<>();
        visited.add(flights.getFirst().originCode());
        FlightDetails previous = null;
        for (FlightDetails flight : flights) {
            if (!visited.add(flight.destinationCode()) || previous != null && !connects(previous, flight)) {
                throw new BusinessException(ErrorCode.INVALID_ITINERARY);
            }
            previous = flight;
        }
    }

    private static boolean connects(FlightDetails previous, FlightDetails next) {
        return previous.destinationCode().equals(next.originCode())
                && previous.date().equals(next.date())
                // A flight landing after midnight leaves no connection on the same day.
                && previous.arrivalTime().isAfter(previous.departureTime())
                && Duration.between(previous.arrivalTime(), next.departureTime()).compareTo(MIN_LAYOVER) >= 0;
    }
}
