package com.iiitb.erp.dto;

import java.time.Instant;

/** The one error shape every failing /api call returns. */
public record ErrorResponse(int status, String error, String message, String path, Instant timestamp) {
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(status, error, message, path, Instant.now());
    }
}
