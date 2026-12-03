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

    private OrderStatus setOrderStatus(PaymentStatus status) {
        return switch (status) {
            case CONFIRMED -> OrderStatus.PAID;
            case CANCELLED -> OrderStatus.CANCELLED;
            case PARTIALLY_PAID -> OrderStatus.PARTIALLY_PAID;
            default -> OrderStatus.PENDING_PAYMENT;
        };
    }

    @RabbitListener(queues = "${ORDERS_QUEUE_NAME}")
    public void listenOrdersPaymentsQueue(@Payload PaymentOrderResponse dto) {
        Order order = repository.findById(dto.orderId()).orElse(null);
        if (order == null) {
            log.warn("Order id : {} do not match any existing order", dto.orderId());
            return;
        }
        order.setStatus(setOrderStatus(dto.paymentStatus()));
        repository.save(order);
    }
}
