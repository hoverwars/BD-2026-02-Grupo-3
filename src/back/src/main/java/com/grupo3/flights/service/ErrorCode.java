package com.grupo3.flights.service;

/** Business errors. The frontend translates these names, so renaming one is an API change. */
public enum ErrorCode {
    REQUIRED_FIELD,
    FIELD_TOO_LONG,
    INVALID_EMAIL,
    INVALID_BIRTH_DATE,
    UNDERAGE,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    EMAIL_ALREADY_USED,
    DOCUMENT_ALREADY_USED,
    INVALID_CREDENTIALS,
    INVALID_AIRPORT,
    SAME_AIRPORT,
    INVALID_FLIGHT_DATE,
    INVALID_LUGGAGE,
    INVALID_MAX_PRICE
}
