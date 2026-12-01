package com.nexus.commerce.payments.producers;

import com.nexus.commerce.payments.dto.OrderRequest;
import jakarta.annotation.PostConstruct;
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

    @PostConstruct
    void init() {
        rabbitTemplate.setReturnsCallback(r ->
                log.error("Mensagem não roteada: {} | exchange='{}' | key='{}' | motivo={}",
                        r.getMessage(), r.getExchange(), r.getRoutingKey(), r.getReplyText()));
    }

    @Value("${ORDERS_QUEUE_NAME}")
    private String routingKey;

    public void publishPayment(OrderRequest dto) { // Still testing
        log.info("Routing key definido: {}", routingKey);
        rabbitTemplate.convertAndSend("", routingKey, dto);
    }

}
