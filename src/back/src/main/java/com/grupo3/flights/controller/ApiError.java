package com.grupo3.flights.controller;

/** Body of every error response: a code to translate and, if relevant, the faulty input. */
public record ApiError(String code, String field) {
}
