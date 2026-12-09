package com.nexus.commerce.orders.services;

import com.nexus.commerce.orders.domain.entity.OrderMessageEvent;
import com.nexus.commerce.orders.domain.enums.EventType;
import com.nexus.commerce.orders.domain.enums.MessageStatus;
import com.nexus.commerce.orders.domain.event.OrderMessageEventCreated;
import com.nexus.commerce.orders.dto.PaymentOrderRequest;
import com.nexus.commerce.orders.exception.ResourceNotFoundException;
import com.nexus.commerce.orders.repositories.OrderMessageEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class OrderMessageEventService {

    private final OrderMessageEventRepository messageEventRepository;
    private final JsonMapper jsonMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${orders.messaging.max-attempts:5}")
    private int maxAttempts;

    @Value("${orders.messaging.retry-delay-ms:5000}")
    private int retryDelayMs;

    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public OrderMessageEvent findByIdOrThrow(UUID eventId) {
        return messageEventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Message event: " + eventId + " not found"));
    }

    @Transactional
    public void saveEvent(PaymentOrderRequest dto) {
        try {
            OrderMessageEvent event = new OrderMessageEvent();

            event.setPayload(jsonMapper.writeValueAsString(dto));
            event.setEventType(EventType.PAYMENT_REQUESTED);
            event.setStatus(MessageStatus.PENDING);
            event.setAttempts(0);
            event.setNextAttemptAt(Instant.now());

            OrderMessageEvent savedEvent = messageEventRepository.save(event);

            // O listener aguarda o commit para publicar o evento
            eventPublisher.publishEvent(new OrderMessageEventCreated(savedEvent.getId()));
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to serialize payment request:", e);
        }
    }

    @Transactional(readOnly = true)
    public List<OrderMessageEvent> findPendingEvents() {
        return messageEventRepository.findTop10ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(MessageStatus.PENDING, Instant.now());
    }



}
