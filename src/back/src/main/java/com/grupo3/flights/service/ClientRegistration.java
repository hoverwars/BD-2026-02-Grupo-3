package com.grupo3.flights.service;

import java.time.LocalDate;

/** Data typed in the sign-up form, not validated yet. */
public record ClientRegistration(
        String documentNumber,
        String firstNames,
        String lastNames,
        LocalDate birthDate,
        String email,
        String password) {
}
