package com.nexus.commerce.payments.dto;

import com.nexus.commerce.payments.domain.enums.PaymentAttemptStatus;

import java.util.UUID;

public record PaymentGatewayResponse(
        String transactionId,
        PaymentAttemptStatus paymentAttemptStatus,
        String failureReason,
        UUID paymentAttemptKey
) {
}