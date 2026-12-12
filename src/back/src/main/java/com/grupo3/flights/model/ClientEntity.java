package com.grupo3.flights.model;

import java.time.LocalDate;

/**
 * A row of the Cliente table: the account a person logs in with.
 *
 * @param id null until the client is stored
 */
public record ClientEntity(Integer id, LocalDate birthDate, String email, String passwordHash) {
}
