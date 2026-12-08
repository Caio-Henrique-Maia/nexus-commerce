package com.nexus.commerce.payments.consumers;

import com.nexus.commerce.payments.domain.entity.Payment;
import com.nexus.commerce.payments.domain.entity.ProcessedEvent;
import com.nexus.commerce.payments.domain.enums.EventType;
import com.nexus.commerce.payments.domain.enums.PaymentStatus;
import com.nexus.commerce.payments.dto.PaymentOrderRequest;
import com.nexus.commerce.payments.exceptions.PermanentPaymentException;
import com.nexus.commerce.payments.exceptions.TemporaryPaymentException;
import com.nexus.commerce.payments.repositories.PaymentRepository;
import com.nexus.commerce.payments.repositories.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentConsumer {

    private final PaymentRepository repository;
    private final ProcessedEventRepository eventRepository;

    @Transactional
    @RabbitListener(queues = "${PAYMENTS_QUEUE_NAME}", containerFactory = "rabbitListenerContainerFactory")
    public void listenPaymentsQueue(@Payload PaymentOrderRequest dto) {
        log.info("Received payment event: {}", dto.eventId());

        if (eventRepository.existsByEventId(dto.eventId())) {
            log.info("Event {} already processed. Skipping duplicate.", dto.eventId());
            return;
        }

        log.info("Event {} not processed. Creating payment.", dto.eventId());

        Payment payment = new Payment();
        payment.setOrderId(dto.orderId());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setOrderTotalAmount(dto.totalAmount());
        repository.save(payment);

        ProcessedEvent event = new ProcessedEvent();
        event.setEventId(dto.eventId());
        event.setEventType(EventType.PAYMENT_REQUESTED);
        eventRepository.save(event);

        log.info("Payment and processed event {} saved successfully.", dto.eventId());

    }
}
