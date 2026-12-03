package com.nexus.commerce.payments.consumers;

import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.domain.enums.PaymentStatus;
import com.nexus.commerce.payments.dto.PaymentOrderRequest;
import com.nexus.commerce.payments.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentConsumer {

    private final PaymentRepository repository;

    @RabbitListener(queues = "${PAYMENTS_QUEUE_NAME}")
    public void listenPaymentsQueue(@Payload PaymentOrderRequest dto) {
        Payment payment = new Payment();
        payment.setOrderId(dto.orderId());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setOrderTotalAmount(dto.totalAmount());
        repository.save(payment);

        log.info("2 - Requisição de pagamento recebida, mensagem consumida");
    }
}
