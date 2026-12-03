package com.nexus.commerce.payments.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        Instant timeStamp,
        int status,
        String error,
        String message,
        Map<String, String> fields
) {

    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(Instant.now(), status, error, message, null);
    }

    public static ErrorResponse ofValidation(int status, String error, String message, Map<String, String> fields) {
        return new ErrorResponse(Instant.now(), status, error, message, fields);
    }
}