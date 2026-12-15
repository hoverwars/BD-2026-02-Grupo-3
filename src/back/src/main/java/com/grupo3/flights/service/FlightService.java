package com.grupo3.flights.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.FlightDetails;
import com.grupo3.flights.model.FlightDetailsEntity;
import com.grupo3.flights.model.FlightSearchCriteria;
import com.grupo3.flights.model.FlightSearchResult;
import com.grupo3.flights.persistence.IFlightRepository;

@Service
public class FlightService implements IFlightService {

    private final IFlightRepository flights;
    private final Clock clock;

    public FlightService(
            IFlightRepository flights,
            Clock clock) {

        this.flights = flights;
        this.clock = clock;
    }

    @Override
    public List<Airport> findAirports() {
        return flights.findAirports();
    }

    @Override
    public FlightDetails findById(int flightId) {
        return flights.findById(flightId)
                .map(FlightService::toDetails)
                .orElseThrow(() -> new BusinessException(ErrorCode.FLIGHT_NOT_FOUND));
    }

    private static FlightDetails toDetails(FlightDetailsEntity entity) {
        return new FlightDetails(entity.id(), entity.routeNumber(), entity.date(), entity.departureTime(),
                entity.scheduledDepartureTime(), entity.arrivalTime(), entity.scheduledArrivalTime(), entity.price(), entity.status(), entity.company(), entity.originCode(),
                entity.originCity(), entity.destinationCode(), entity.destinationCity());
    }

    @Override
    public List<FlightSearchResult> search(
            String origin,
            String destination,
            String date,
            String maxPrice) {

        origin = normalizeAirport(origin, "origin");
        destination = normalizeAirport(
                destination, "destination");

        if (origin.equals(destination)) {
            throw new BusinessException(
                    ErrorCode.SAME_AIRPORT,
                    "destination");
        }

        LocalDate flightDate = parseDate(date);
        Long price = parsePrice(maxPrice);

        List<Airport> airports = flights.findAirports();

        validateAirport(airports, origin, "origin");
        validateAirport(
                airports, destination, "destination");

        return flights.search(
                new FlightSearchCriteria(
                        origin,
                        destination,
                        flightDate,
                        price));
    }

    private String normalizeAirport(
            String code, String field) {

        if (code == null || code.isBlank()) {
            throw new BusinessException(
                    ErrorCode.REQUIRED_FIELD, field);
        }

        String normalized =
                code.trim().toUpperCase(Locale.ROOT);

        if (!normalized.matches("[A-Z]{3}")) {
            throw new BusinessException(
                    ErrorCode.INVALID_AIRPORT, field);
        }

        return normalized;
    }

    private void validateAirport(
            List<Airport> airports,
            String code,
            String field) {

        boolean exists = airports.stream()
                .anyMatch(a -> a.code().equals(code));

        if (!exists) {
            throw new BusinessException(
                    ErrorCode.INVALID_AIRPORT, field);
        }
    }

    private LocalDate parseDate(String value) {

        if (value == null || value.isBlank()) {
            throw new BusinessException(
                    ErrorCode.REQUIRED_FIELD, "date");
        }

        try {
            LocalDate date = LocalDate.parse(value);

            if (date.isBefore(LocalDate.now(clock))) {
                throw new BusinessException(
                        ErrorCode.INVALID_FLIGHT_DATE,
                        "date");
            }

            return date;

        } catch (DateTimeParseException e) {
            throw new BusinessException(
                    ErrorCode.INVALID_FLIGHT_DATE,
                    "date");
        }
    }

    private Long parsePrice(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            long price = Long.parseLong(value.trim());

            if (price <= 0) {
                throw new NumberFormatException();
            }

            return price;

        } catch (NumberFormatException e) {
            throw new BusinessException(
                    ErrorCode.INVALID_MAX_PRICE,
                    "maxPrice");
        }
    }
}