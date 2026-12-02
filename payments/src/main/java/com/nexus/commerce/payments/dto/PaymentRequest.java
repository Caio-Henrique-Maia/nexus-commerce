package com.nexus.commerce.payments.dto;

import com.nexus.commerce.payments.domain.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentRequest(
        @Positive(message = "Please inform a valid Order id")
        Long orderId,

        @NotNull(message = "Please inform a valid payment method")
        PaymentMethod paymentMethod,

        @Positive(message = "The value to be paid must be greater than zero")
        BigDecimal paidAmount
) {
}

