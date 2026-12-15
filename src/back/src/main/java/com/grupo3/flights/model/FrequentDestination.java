package com.grupo3.flights.model;

/** A destination the client has bought more than one ticket to. */
public record FrequentDestination(String code, String city, int visits) {
}
