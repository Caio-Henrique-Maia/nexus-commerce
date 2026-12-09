package com.nexus.commerce.orders.dto;

public record OrderPaymentPublishResult(
        boolean acknowledged,
        boolean returned,
        String reason
) {

    public boolean successful() {
        return acknowledged && !returned;
    }
}