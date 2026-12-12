package com.grupo3.flights.model;

/** A client joined with their person, as read from the database. */
public record ClientProfileEntity(int id, String email, String firstNames, String lastNames) {
}
