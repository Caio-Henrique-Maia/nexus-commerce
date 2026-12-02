package com.nexus.commerce.orders.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Configuration
public class RabbitMQConfiguration {

    @Value("${ORDERS_QUEUE_NAME}")
    private String queueName;

    @Bean
    public Queue ordersQueue() {
        return new Queue(queueName, true);
    }

    @Bean
    public JacksonJsonMessageConverter convertMessage() {
        JsonMapper mapper = new JsonMapper();
        return new JacksonJsonMessageConverter(mapper);
    }

}
