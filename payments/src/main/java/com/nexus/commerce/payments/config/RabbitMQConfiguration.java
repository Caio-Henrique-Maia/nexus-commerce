package com.nexus.commerce.payments.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfiguration {

    @Bean
    public JacksonJsonMessageConverter convertMessage() {
        JsonMapper mapper = new JsonMapper();
        return new JacksonJsonMessageConverter(mapper);
    }
}
