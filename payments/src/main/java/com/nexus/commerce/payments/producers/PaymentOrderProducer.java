package com.nexus.commerce.payments.producers;

import com.nexus.commerce.payments.dto.PaymentOrderRequest;
import com.nexus.commerce.payments.dto.PaymentOrderResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentOrderProducer {
    final RabbitTemplate rabbitTemplate;

    @Value("${ORDERS_QUEUE_NAME}")
    private String routingKey;

    public void publishPaymentOrder(PaymentOrderResponse dto) {
        String correlationId = UUID.randomUUID().toString();
        CorrelationData correlationData = new CorrelationData(correlationId);

        rabbitTemplate.convertAndSend(
                "",
                routingKey,
                dto,
                message -> {
                    message.getMessageProperties()
                            .setMessageId(dto.orderId().toString());
                    return message;
                },
                correlationData
        );

        correlationData.getFuture().whenComplete((confirm, exception) -> {

            if (exception != null) { // Erro ao receber confirmação do publicador
                log.error("Error receiving publisher confirmation. Order ID: {}", dto.orderId(), exception);
                return;
            }
            if (!confirm.ack()) { // Confirmação não foi reconhecida (not acknowledge - NACK)
                log.error("Event ID: {}. Reason: {}", dto.orderId(), confirm.reason());
                return;
            }

            var returned = correlationData.getReturned();

            if (returned != null) {
                log.error("Message returned. Event ID: {}. Exchange: {}. Routing key: {}. Reason: {}",
                        dto.orderId(),
                        returned.getExchange(),
                        returned.getRoutingKey(),
                        returned.getReplyText()
                );
                return;
            }

            log.info("Message successfully confirmed and routed. Event ID: {}", dto.orderId());
        });
    }

}
