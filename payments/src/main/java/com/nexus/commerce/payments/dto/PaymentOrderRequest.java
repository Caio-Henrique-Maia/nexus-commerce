package com.nexus.commerce.payments.dto;



import java.math.BigDecimal;
import java.util.UUID;

public record PaymentOrderRequest(
        UUID eventId,
        Long orderId,
        BigDecimal totalAmount
) {
}

