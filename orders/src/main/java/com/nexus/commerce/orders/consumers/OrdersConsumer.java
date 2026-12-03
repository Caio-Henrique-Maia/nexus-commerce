package com.nexus.commerce.orders.consumers;

import com.nexus.commerce.orders.domain.entity.Order;
import com.nexus.commerce.orders.domain.enums.OrderStatus;
import com.nexus.commerce.orders.domain.enums.PaymentStatus;
import com.nexus.commerce.orders.dto.PaymentOrderRequest;
import com.nexus.commerce.orders.dto.PaymentOrderResponse;
import com.nexus.commerce.orders.repositories.OrderRepository;
import com.nexus.commerce.orders.services.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrdersConsumer {
    private final OrderRepository repository;

    @RabbitListener(queues = "${ORDERS_QUEUE_NAME}")
    public void listenOrdersPaymentsQueue(@Payload PaymentOrderResponse dto) {
        log.info("4 - Tentativa de pagamento registrada, consumindo mensagem na fila de orders");

        Order order = repository.findById(dto.orderId()).orElse(null);
        if (order == null) {
            log.warn("Order id : {} do not match any existing order", dto.orderId());
            return;
        }

        log.info("Order id : {}", dto.orderId());
        log.info("Value paid : {}", dto.valuePaid());
        log.info("Payment status : {}", dto.paymentStatus());

        if (dto.paymentStatus() == PaymentStatus.CONFIRMED) {
            order.setStatus(OrderStatus.PAID);
        } else if (dto.paymentStatus() == PaymentStatus.CANCELLED) {
            order.setStatus(OrderStatus.CANCELLED);
        } else {
            order.setStatus(OrderStatus.PENDING_PAYMENT);
        }
        repository.save(order);
    }
}
