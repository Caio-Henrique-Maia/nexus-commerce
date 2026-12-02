package com.nexus.commerce.orders.dto;


import java.math.BigDecimal;

public record PaymentRequest(
        Long orderId,
        BigDecimal totalAmount
) {
}
