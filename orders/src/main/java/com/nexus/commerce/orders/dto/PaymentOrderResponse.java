package com.nexus.commerce.orders.dto;

import com.nexus.commerce.orders.domain.enums.PaymentStatus;

import java.math.BigDecimal;

public record PaymentOrderResponse(
        Long orderId,
        BigDecimal valuePaid,
        PaymentStatus paymentStatus
) {
}
