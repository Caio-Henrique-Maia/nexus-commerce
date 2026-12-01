package com.nexus.commerce.orders.consumers;

import com.nexus.commerce.orders.dto.OrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrdersConsumer {

    @RabbitListener(queues = "${ORDERS_QUEUE_NAME}")
    public void listenOrdersQueue(@Payload OrderRequest dto) {
        log.info("Message received: {}", dto);
    }
}
