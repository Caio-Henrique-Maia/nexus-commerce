package com.nexus.commerce.payments.consumers;

import com.nexus.commerce.payments.dto.PaymentOrderRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentDlqConsumer {

    @Transactional
    @RabbitListener(queues = "${PAYMENTS_DEAD_LETTER_QUEUE_NAME}")
    public void listenPaymentsDlq(@Payload PaymentOrderRequest dto) {

    }
}
