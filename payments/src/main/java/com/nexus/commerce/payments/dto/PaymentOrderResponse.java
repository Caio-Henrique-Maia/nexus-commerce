package com.nexus.commerce.payments.dto;

import com.nexus.commerce.payments.domain.enums.PaymentStatus;

import java.math.BigDecimal;

public record PaymentOrderResponse (
        Long orderId,
        BigDecimal valuePaid,
        PaymentStatus paymentStatus
){
}
