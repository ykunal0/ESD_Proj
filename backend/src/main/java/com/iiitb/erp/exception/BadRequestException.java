package com.iiitb.erp.exception;

/** A request that is well-formed but makes no sense (e.g. contradictory filters). Mapped to 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
