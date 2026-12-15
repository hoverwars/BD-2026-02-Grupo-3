package com.grupo3.flights.model;

/** One destination airport of the tickets of a client, with its number of tickets. */
public record FrequentDestinationEntity(String airportCode, String city, int visits) {
}
