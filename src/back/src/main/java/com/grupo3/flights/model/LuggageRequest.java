package com.grupo3.flights.model;

import java.math.BigDecimal;

public record LuggageRequest(
        String type,
        BigDecimal weight,
        BigDecimal length,
        BigDecimal width,
        BigDecimal height
) {}