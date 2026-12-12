package com.grupo3.flights.model;

/** What can be shown about a client. It never carries the password hash. */
public record ClientProfile(int id, String email, String firstNames, String lastNames) {
}
