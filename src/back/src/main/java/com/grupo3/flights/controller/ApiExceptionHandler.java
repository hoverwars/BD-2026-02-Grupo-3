package com.grupo3.flights.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.grupo3.flights.model.ApiError;
import com.grupo3.flights.service.BusinessException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ApiError> businessError(BusinessException e) {
        HttpStatus status = switch (e.code()) {
            case EMAIL_ALREADY_USED, DOCUMENT_ALREADY_USED -> HttpStatus.CONFLICT;
            case INVALID_CREDENTIALS -> HttpStatus.UNAUTHORIZED;
            case PAYMENT_DECLINED -> HttpStatus.PAYMENT_REQUIRED;
            case FLIGHT_NOT_FOUND, TICKET_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case FLIGHT_NOT_AVAILABLE, FLIGHT_FULL, INVALID_ITINERARY, TICKET_NOT_CANCELLABLE ->
                    HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(new ApiError(e.code().name(), e.field()));
    }

    @ExceptionHandler(NotAuthenticatedException.class)
    ResponseEntity<ApiError> notAuthenticated() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiError("NOT_AUTHENTICATED", null));
    }

    /** Malformed JSON or unreadable date. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> unreadableRequest() {
        return ResponseEntity.badRequest().body(new ApiError("INVALID_REQUEST", null));
    }
}
