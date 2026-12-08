package com.nexus.commerce.orders.producers;

import com.nexus.commerce.orders.dto.PaymentOrderRequest;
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
public class OrderPaymentProducer {

    final RabbitTemplate rabbitTemplate;

    @Value("${PAYMENTS_QUEUE_NAME}")
    // Payments porque ao criar uma order será automaticamente criado um evento em payments, para que esse orders possa ser pago
    private String routingKey;

    public void publishPaymentRequest(PaymentOrderRequest dto) {

        String correlationId = UUID.randomUUID().toString();
        CorrelationData correlationData = new CorrelationData(correlationId); // Essa correlação será feita para se ter uma investigação individual por publicação (evento) sendo possível identificar a partir do evento específico

        log.info("Publishing payment request. Event ID: {}", dto.eventId());

        rabbitTemplate.convertAndSend(
                "", // Exchange padrão
                routingKey, // RoutingKey para fazer o binding
                dto, // Objeto que srá enviado
                message -> {
                    message.getMessageProperties()
                            .setMessageId(dto.eventId().toString());
                    return message; // Qual mensagem será enviada (coloco como o ID do evento para ajudar na identificação de comunicação)
                },
                correlationData // Correlação entre mensagem enviada e o objeto
        );

        // A partir daqui é tratamento da troca de mensagens, usando future

        correlationData.getFuture().whenComplete((confirm, exception) -> {

            if (exception != null) { // Erro ao receber confirmação do publicador
                log.error("Error receiving publisher confirmation. Event ID: {}", dto.eventId(), exception);
                return;
            }
            if (!confirm.ack()) { // Confirmação não foi reconhecida (not acknowledge - NACK)
                log.error("Event ID: {}. Reason: {}", dto.eventId(), confirm.reason());
                return;
            }

            var returned = correlationData.getReturned();

            if (returned != null) { // Não teve erro, nem ACK, nem NACK, mas a resposta retornou
                log.error("Message returned. Event ID: {}. Exchange: {}. Routing key: {}. Reason: {}",
                        dto.eventId(),
                        returned.getExchange(),
                        returned.getRoutingKey(),
                        returned.getReplyText()
                );
                return;
            }

            log.info("Message successfully confirmed and routed. Event ID: {}", dto.eventId());
        });
    }
}
