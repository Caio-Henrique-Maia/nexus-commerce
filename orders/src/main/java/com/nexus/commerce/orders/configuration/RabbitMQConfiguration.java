package com.nexus.commerce.orders.configuration;

import com.nexus.commerce.orders.exception.TemporaryOrderException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.config.StatelessRetryOperationsInterceptor;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.rabbitmq.autoconfigure.RabbitTemplateCustomizer;
import org.springframework.boot.rabbitmq.autoconfigure.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Slf4j
@Configuration
// Todos os comentários feitos dentro da aplicação Payments cabem exatamente aqui
public class RabbitMQConfiguration {

    @Value("${ORDERS_QUEUE_NAME}")
    private String ordersQueueName;

    @Value("${ORDERS_DEAD_LETTER_EXCHANGE}")
    private String dlxName;

    @Value("${ORDERS_DEAD_LETTER_ROUTING_KEY}")
    private String dlqRoutingKey;

    @Value("${ORDERS_DEAD_LETTER_QUEUE_NAME}")
    private String dlqName;

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public Queue ordersDlq() {
        return QueueBuilder.durable(dlqName).build();
    }

    @Bean
    public DirectExchange ordersDlx() {
        return new DirectExchange(dlxName);
    }

    @Bean
    public Queue ordersQueue() {
        return QueueBuilder.durable(ordersQueueName)
                .deadLetterExchange(dlxName)
                .deadLetterRoutingKey(dlqRoutingKey)
                .build();
    }

    @Bean
    public Binding ordersDlqBinding() {
        return BindingBuilder
                .bind(ordersDlq())
                .to(ordersDlx())
                .with(dlqRoutingKey);
    }


    @Bean
    public StatelessRetryOperationsInterceptor ordersRetryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .configureRetryPolicy(policy -> policy
                        .includes(TemporaryOrderException.class)
                        .maxRetries(3)
                        .delay(Duration.ofSeconds(2))
                        .multiplier(2.0)
                        .maxDelay(Duration.ofSeconds(4))
                )
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter,
            StatelessRetryOperationsInterceptor ordersRetryInterceptor) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();

        configurer.configure(factory, connectionFactory);

        factory.setMessageConverter(messageConverter);
        factory.setAdviceChain(ordersRetryInterceptor);

        return factory;
    }

    @Bean
    public RabbitTemplateCustomizer rabbitTemplateCustomizer() {
        return rabbitTemplate -> rabbitTemplate.setReturnsCallback(returned -> {

            var properties = returned.getMessage().getMessageProperties();

            log.warn(
                    "RabbitMQ returned message | replyCode={} | replyText={} | exchange={} | routingKey={} | messageId={}",
                    returned.getReplyCode(),
                    returned.getReplyText(),
                    returned.getExchange(),
                    returned.getRoutingKey(),
                    properties.getMessageId()
            );
        });
    }
}
