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
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
public class SimulatedPaymentGateway implements PaymentGateway {

    // Regra fictícia: pagamentos acima de 10000 não podem ser feitos por boleto
    private static final BigDecimal MAX_TICKET_VALUE = BigDecimal.valueOf(10000L);

    private final AtomicReference<GatewayMode> gatewayMode;

    public SimulatedPaymentGateway(
            @Value("${GATEWAY_MODE:AVAILABLE}") GatewayMode initialMode) {
        this.gatewayMode = new AtomicReference<>(initialMode);
    }

    @Override
    public GatewayMode getGatewayMode() {
        return gatewayMode.get();
    }

    @Override
    public void setGatewayMode(GatewayMode mode) {
        var previous = gatewayMode.getAndSet(mode);
        log.info("Gateway mode changed from {} to {}", previous, mode);
    }

    @Override
    public PaymentGatewayResponse simulate(PaymentGatewayRequest request) {
        if (gatewayMode.get() == GatewayMode.UNAVAILABLE) {
            return new PaymentGatewayResponse(
                    null,
                    PaymentAttemptStatus.UNKNOW,
                    "Gateway unavailable",
                    UUID.randomUUID()
            );
        }

        if (request.paymentMethod() == PaymentMethod.TICKET
                && request.amount().compareTo(MAX_TICKET_VALUE) > 0) {
            return new PaymentGatewayResponse(
                    UUID.randomUUID().toString(),
                    PaymentAttemptStatus.FAILED,
                    "For payments above 10.000 this Payment Method is not allowed",
                    UUID.randomUUID()
            );
        }

        return new PaymentGatewayResponse(
                UUID.randomUUID().toString(),
                PaymentAttemptStatus.SUCCEEDED,
                null,
                UUID.randomUUID()
        );
    }
}