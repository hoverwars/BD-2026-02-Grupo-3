package com.grupo3.flights.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.grupo3.flights.model.Airport;
import com.grupo3.flights.model.DailyPrice;
import com.grupo3.flights.model.FlightDetails;
import com.grupo3.flights.model.FlightDetailsEntity;
import com.grupo3.flights.model.FlightSearchCriteria;
import com.grupo3.flights.model.FlightSort;
import com.grupo3.flights.model.Itinerary;
import com.grupo3.flights.persistence.IFlightRepository;

@Service
public class FlightService implements IFlightService {

    private static final int PRICE_CALENDAR_DAYS = 14;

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
    public Itinerary findItinerary(List<Integer> flightIds) {
        ItineraryValidator.validateFlightIds(flightIds, "flights");
        Map<Integer, FlightDetails> found = findFlights(flightIds);
        List<FlightDetails> legs = flightIds.stream()
                .map(id -> Optional.ofNullable(found.get(id))
                        .orElseThrow(() -> new BusinessException(ErrorCode.FLIGHT_NOT_FOUND)))
                .toList();
        ItineraryValidator.validateConnections(legs);
        return toItinerary(legs);
    }

    private Map<Integer, FlightDetails> findFlights(Collection<Integer> flightIds) {
        return flights.findByIds(flightIds).stream()
                .collect(Collectors.toMap(FlightDetailsEntity::id, FlightService::toDetails));
    }

    private static Itinerary toItinerary(List<FlightDetails> legs) {
        BigDecimal price = legs.stream()
                .map(FlightDetails::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Itinerary(legs, price);
    }

    private static FlightDetails toDetails(FlightDetailsEntity entity) {
        return new FlightDetails(entity.id(), entity.routeNumber(), entity.date(), entity.departureTime(),
                entity.scheduledDepartureTime(), entity.arrivalTime(), entity.scheduledArrivalTime(), entity.price(), entity.status(), entity.company(), entity.originCode(),
                entity.originCity(), entity.destinationCode(), entity.destinationCity());
    }

    @Override
    public List<Itinerary> search(
            String origin,
            String destination,
            String date,
            String maxPrice,
            String sort) {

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
        FlightSort order = parseSort(sort);

        validateAirports(origin, destination);

        List<List<Integer>> itineraries = flights.searchItineraries(
                new FlightSearchCriteria(
                        origin,
                        destination,
                        flightDate,
                        price,
                        order),
                ItineraryValidator.MIN_LAYOVER,
                now());
        if (itineraries.isEmpty()) {
            return List.of();
        }

        // Journeys share flights: each one is read once.
        Map<Integer, FlightDetails> found = findFlights(
                itineraries.stream().flatMap(List::stream).collect(Collectors.toSet()));
        return itineraries.stream()
                .map(ids -> toItinerary(ids.stream().map(found::get).toList()))
                .toList();
    }

    @Override
    public List<DailyPrice> findDailyPrices(String origin, String destination, String date) {
        origin = normalizeAirport(origin, "origin");
        destination = normalizeAirport(destination, "destination");
        if (origin.equals(destination)) {
            throw new BusinessException(ErrorCode.SAME_AIRPORT, "destination");
        }
        LocalDate from = parseDate(date);
        validateAirports(origin, destination);

        LocalDate to = from.plusDays(PRICE_CALENDAR_DAYS - 1);
        return flights.findDailyPrices(origin, destination, from, to, now()).stream()
                .map(day -> new DailyPrice(day.date(), day.lowestPrice(), day.flights()))
                .toList();
    }

    /** A flight leaving at this time or earlier has departed, delay included. */
    private LocalDateTime now() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
    }

    private void validateAirports(String origin, String destination) {
        List<Airport> airports = flights.findAirports();
        validateAirport(airports, origin, "origin");
        validateAirport(airports, destination, "destination");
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

    private FlightSort parseSort(String value) {

        if (value == null || value.isBlank()) {
            return FlightSort.PRICE;
        }

        return switch (value) {
            case "price" -> FlightSort.PRICE;
            case "departure" -> FlightSort.DEPARTURE;
            case "departureDesc" -> FlightSort.DEPARTURE_DESC;
            default -> throw new BusinessException(
                    ErrorCode.INVALID_SORT, "sort");
        };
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