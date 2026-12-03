package com.nexus.commerce.payments.dto;



import java.math.BigDecimal;

public record PaymentOrderRequest(
        Long orderId,
        BigDecimal totalAmount
) {
}

