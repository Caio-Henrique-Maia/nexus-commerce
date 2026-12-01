package com.nexus.commerce.payments.dto;

import com.nexus.commerce.payments.domain.enums.PaymentMethod;

import java.math.BigDecimal;

public record PaymentRequest(
        Long orderId,
        PaymentMethod paymentMethod,
        BigDecimal paidAmount
) {
}
