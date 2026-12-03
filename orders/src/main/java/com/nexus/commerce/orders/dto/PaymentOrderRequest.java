package com.nexus.commerce.orders.dto;


import java.math.BigDecimal;

public record PaymentOrderRequest(
        Long orderId,
        BigDecimal totalAmount
) {
}
