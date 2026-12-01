package com.nexus.commerce.payments.producers;

import com.nexus.commerce.payments.dto.PaymentRequest;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PaymentProducer {

    final RabbitTemplate rabbitTemplate;

    public PaymentProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Value("${ORDERS_QUEUE_NAME}")
    private String routingKey;

    public void publishPayment(PaymentRequest dto) { // Still testing
        rabbitTemplate.convertAndSend("", routingKey, dto);
    }

}
