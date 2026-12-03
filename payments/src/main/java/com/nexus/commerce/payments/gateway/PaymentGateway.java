package com.nexus.commerce.payments.gateway;

import com.nexus.commerce.payments.dto.PaymentGatewayRequest;
import com.nexus.commerce.payments.dto.PaymentGatewayResponse;

public interface PaymentGateway {
    PaymentGatewayResponse simulate(PaymentGatewayRequest request);

    GatewayMode getGatewayMode();

    void setGatewayMode(GatewayMode mode);
}