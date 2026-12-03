package com.nexus.commerce.payments.gateway;

import com.nexus.commerce.payments.domain.enums.PaymentAttemptStatus;
import com.nexus.commerce.payments.domain.enums.PaymentMethod;
import com.nexus.commerce.payments.dto.PaymentGatewayRequest;
import com.nexus.commerce.payments.dto.PaymentGatewayResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
public class SimulatedPaymentGateway implements PaymentGateway {

    @Value("${GATEWAY_MODE}")
    private GatewayMode gatewayMode;

    // Regra fictícia, pagamentos acima de 10000 não podem ser realizados por boleto
    private static final BigDecimal MAX_TICKET_VALUE = BigDecimal.valueOf(10000L);

    @Override
    public PaymentGatewayResponse simulate(PaymentGatewayRequest request) {
        if (gatewayMode == GatewayMode.UNAVAILABLE) {
            return new PaymentGatewayResponse(
                    null,
                    PaymentAttemptStatus.UNKNOW,
                    "Gateway unavailable",
                    UUID.randomUUID()
            );
        }

        if (request.paymentMethod().equals(PaymentMethod.TICKET) && request.amount().compareTo(MAX_TICKET_VALUE) >= 1) {
            return new PaymentGatewayResponse(
                    UUID.randomUUID().toString(),
                    PaymentAttemptStatus.FAILED,
                    ("For payments above 10.000 this Payment Method is not allowed"),
                    UUID.randomUUID());
        }


        return new PaymentGatewayResponse(
                UUID.randomUUID().toString(),
                PaymentAttemptStatus.SUCCEEDED,
                null,
                UUID.randomUUID());
    }
}