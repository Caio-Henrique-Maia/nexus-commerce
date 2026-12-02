package com.nexus.commerce.payments.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfiguration {

    @Value("${PAYMENTS_QUEUE_NAME}")
    private String paymentsQueueName;

    @Bean
    public Queue paymentsQueue() {
        return new Queue(paymentsQueueName, true);
    }

    @Bean
    public JacksonJsonMessageConverter convertMessage() {
        JsonMapper mapper = new JsonMapper();
        return new JacksonJsonMessageConverter(mapper);
    }
}
