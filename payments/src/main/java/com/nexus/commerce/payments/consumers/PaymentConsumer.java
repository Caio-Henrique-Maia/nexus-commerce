package com.nexus.commerce.payments.consumers;

import com.nexus.commerce.payments.dto.PaymentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentConsumer {

    @RabbitListener(queues = "${PAYMENTS_QUEUE_NAME}")
    public void listenPaymentsQueue(@Payload PaymentRequest dto) {
        // TODO: MONTAR A LOGICA DO QUE VAI ACONTECER QUANDO ESSE METODO FOR CHAMADO
        // ORDER ID E TOTAL AMOUNT VÃO SER CHAMADOS
        // O PAYMENT FICA EM ABERTO ATÉ O CLIENTE FAZER O PAGAMENTO? DEPOIS ESCOLHE A FORMA DE PAGAMENTO?
    }
}
