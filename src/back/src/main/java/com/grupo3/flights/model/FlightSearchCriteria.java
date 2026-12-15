package com.grupo3.flights.model;

import java.time.LocalDate;

public record FlightSearchCriteria(
        String origin,
        String destination,
        LocalDate date,
        Long maxPrice,
        FlightSort sort
) {}