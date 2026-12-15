package com.grupo3.flights.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record FlightSearchResult(
        int id,
        String routeNumber,
        LocalDate date,
        LocalTime departureTime,
        LocalTime scheduledDepartureTime,
        LocalTime arrivalTime,
        BigDecimal price,
        String status,
        String company,
        String originCode,
        String originCity,
        String destinationCode,
        String destinationCity
) {}