package com.nexus.commerce.payments.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.DeclarationExceptionEvent;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfiguration {

    @Value("${PAYMENTS_QUEUE_NAME}")
    private String paymentsQueueName;

    @Value("${PAYMENTS_DEAD_LETTER_EXCHANGE}")
    private String dlxName;

    @Value("${PAYMENTS_DEAD_LETTER_ROUTING_KEY}")
    private String dlqRoutingKey;

    @Value("${PAYMENTS_DEAD_LETTER_QUEUE_NAME}")
    private String dlqName;

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public Queue paymentsQueue() {
        return QueueBuilder.durable(paymentsQueueName)
                .deadLetterExchange(dlxName)
                .deadLetterRoutingKey(dlqRoutingKey)
                .build(); // Essa é a fila padrão para pagamentos
    }

    @Bean
    public DirectExchange paymentsDlx() {
        return new DirectExchange(dlxName); // Essa é o direct exchange de troca de dead letter
    }

    @Bean
    public Queue paymentsDlq() {
        return QueueBuilder.durable(dlqName).build(); // Essa é a fila de Dead Letter
    }

    @Bean
    public Binding paymentsDlqBinding() {
        return BindingBuilder
                .bind(paymentsDlq())
                .to(paymentsDlx())
                .with(dlqRoutingKey); // Aqui que se faz o binding entre o dlq e a dlx
    }

}
