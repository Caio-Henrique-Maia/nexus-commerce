package com.nexus.commerce.payments.producers;

import com.nexus.commerce.payments.dto.PaymentOrderRequest;
import com.nexus.commerce.payments.dto.PaymentOrderResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentOrderProducer {

    final RabbitTemplate rabbitTemplate;

    @PostConstruct
    void init() {
        rabbitTemplate.setReturnsCallback(r ->
                log.error("Mensagem não roteada: {} | exchange='{}' | key='{}' | motivo={}",
                        r.getMessage(), r.getExchange(), r.getRoutingKey(), r.getReplyText())); // TODO: CASO FALHAR USAR ESSE METODO AQUI PARA MELHORAR
    }

    @Value("${ORDERS_QUEUE_NAME}")
    private String routingKey;

    public void publishPaymentOrder(PaymentOrderResponse dto) {
        log.info("3 - Tentativa de pagamento registrada, enviando mensagem para a fila de orders");
        rabbitTemplate.convertAndSend("", routingKey, dto);
    }

}
