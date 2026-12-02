package com.nexus.commerce.payments.dto;


import java.math.BigDecimal;

public record PaymentRequest(
        Long orderId,
        BigDecimal totalAmount
) {
}

