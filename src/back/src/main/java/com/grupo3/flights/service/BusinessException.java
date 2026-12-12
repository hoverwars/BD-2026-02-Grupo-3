package com.grupo3.flights.service;

/** A business rule was broken. */
public class BusinessException extends RuntimeException {

    private final ErrorCode code;
    private final String field;

    public BusinessException(ErrorCode code) {
        this(code, null);
    }

    /** @param field name of the offending input, or null if the error is not tied to one */
    public BusinessException(ErrorCode code, String field) {
        super(field == null ? code.name() : code.name() + ": " + field);
        this.code = code;
        this.field = field;
    }

    public ErrorCode code() {
        return code;
    }

    public String field() {
        return field;
    }
}
