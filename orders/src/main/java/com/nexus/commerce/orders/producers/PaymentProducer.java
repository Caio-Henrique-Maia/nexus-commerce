package com.nexus.commerce.orders.producers;

import com.nexus.commerce.orders.dto.PaymentOrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentProducer {

    final RabbitTemplate rabbitTemplate;

    @Value("${PAYMENTS_QUEUE_NAME}")
    private String routingKey;

    public void publishPaymentRequest(PaymentOrderRequest dto) {
        log.info(" 1 - Payment producer (orders) chamado, enviando requisição de pagamento para a fila");
        rabbitTemplate.convertAndSend("", routingKey, dto);
    }
}
