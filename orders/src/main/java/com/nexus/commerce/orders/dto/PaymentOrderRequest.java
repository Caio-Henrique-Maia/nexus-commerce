package com.nexus.commerce.orders.dto;


import java.math.BigDecimal;
import java.util.UUID;

public record PaymentOrderRequest(
        UUID eventId,
        Long orderId,
        BigDecimal totalAmount
) {
}
