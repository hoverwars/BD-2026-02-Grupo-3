package com.grupo3.flights.model;

/**
 * A row of the Persona table. A person may be a client, a pilot and/or flight staff.
 *
 * @param id       null until the person is stored
 * @param clientId null when the person has no client account
 */
public record PersonEntity(Integer id, String documentNumber, String firstNames, String lastNames, Integer clientId) {
}
