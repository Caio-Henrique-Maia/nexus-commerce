package com.nexus.commerce.payments.dto;

import com.nexus.commerce.payments.domain.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentGatewayRequest(
        @NotNull(message = "Please provide a order id")
        @Positive(message = "The order id must be greater than zero")
        Long orderId,

        @Positive(message = "The amount to be paid must be greater than zero")
        BigDecimal amount,

        @NotNull(message = "Please inform a Payment Method")
        PaymentMethod paymentMethod
) {
}