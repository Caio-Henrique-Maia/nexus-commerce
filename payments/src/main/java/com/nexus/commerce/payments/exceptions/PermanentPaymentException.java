package com.nexus.commerce.payments.exceptions;

public class PermanentPaymentException extends RuntimeException {
    public PermanentPaymentException(String message) {
        super(message);
    }
}
