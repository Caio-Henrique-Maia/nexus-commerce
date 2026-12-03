package com.nexus.commerce.payments.dto;

import com.nexus.commerce.payments.domain.enums.PaymentAttemptStatus;

public record PaymentGatewayResponse(
        String transactionId,
        PaymentAttemptStatus paymentAttemptStatus,
        String failureReason
) {
}