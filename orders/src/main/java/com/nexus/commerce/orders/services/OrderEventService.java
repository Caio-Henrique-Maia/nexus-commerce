package com.nexus.commerce.orders.services;

import com.nexus.commerce.orders.domain.entity.OrderEvents;
import com.nexus.commerce.orders.dto.PaymentOrderRequest;
import com.nexus.commerce.orders.repositories.OrderEventsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
@Service
public class OrderEventService {

    private final OrderEventsRepository eventsRepository;
    private final ObjectMapper objectMapper;

    public void saveEventOrderCreated(PaymentOrderRequest dto) {
        try {
            OrderEvents event = new OrderEvents();
            event.setAggregateType("ORDER");
            event.setAggregateId(dto.orderId().toString());
            event.setEventType("PAYMENT_REQUESTED");
            event.setPayload(objectMapper.writeValueAsString(dto));
            eventsRepository.save(event);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to serialize order event", e);
        }
    }
}
