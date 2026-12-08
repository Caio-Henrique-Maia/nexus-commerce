package com.nexus.commerce.payments.config;

import com.nexus.commerce.payments.consumers.PaymentConsumer;
import com.nexus.commerce.payments.exceptions.PermanentPaymentException;
import com.nexus.commerce.payments.exceptions.TemporaryPaymentException;

import java.time.Duration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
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

@Slf4j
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

    /// Aqui é criada a conversão entre os DTO's ou objetos que passarem pela fila, sendo convertido em JSON
    ///
    /// @return {@link MessageConverter}
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }


    /// Aqui é criado a fila DLQ de payments, para reprocessamento de mensagens que não puderam ser consumidas pelo {@link PaymentConsumer}
    ///
    /// @return Objeto do tipo {@link Queue}
    @Bean
    public Queue paymentsDlq() {
        return QueueBuilder.durable(dlqName).build();
    }

    /// Aqui é criado o exchange da fila, ele que será responsável por fazer a ligação com a {@link #paymentsDlq()}
    ///
    /// @return Objeto do tipo {@link DirectExchange}
    @Bean
    public DirectExchange paymentsDlx() {
        return new DirectExchange(dlxName);
    }

    /// Aqui é criado a fila padrão de pagamentos, com as configurações de {@link #paymentsDlx()} e {@link #paymentsDlq()}
    ///
    /// @return Objeto do tipo {@link Queue} que será usado no {@link PaymentConsumer}
    @Bean
    public Queue paymentsQueue() {
        return QueueBuilder.durable(paymentsQueueName)
                .deadLetterExchange(dlxName)
                .deadLetterRoutingKey(dlqRoutingKey)
                .build();
    }

    /// Aqui é criado o binding (ligação) entre a {@link #paymentsDlq()} e a {@link #paymentsQueue()}
    ///
    /// @return Objeto do tipo {@link Binding} utilizando a RoutingKey definida
    /// @implNote em caso de não definição específica de RoutingKey, como está sendo utilizado um {@link DirectExchange} a binding key será o nome da fila
    @Bean
    public Binding paymentsDlqBinding() {
        return BindingBuilder
                .bind(paymentsDlq())
                .to(paymentsDlx())
                .with(dlqRoutingKey);
    }

    /// Aqui é criado o interceptor da fila, aqui se faz a configuração de retries, o que pode ser retentado e o que deve ir diretamente para a {@link #paymentsDlq()}
    ///
    /// @return Objeto do tipo {@link StatelessRetryOperationsInterceptor}
    @Bean
    public StatelessRetryOperationsInterceptor paymentRetryInterceptor() {
        return RetryInterceptorBuilder.stateless()
                .configureRetryPolicy(policy -> policy
                                .includes(TemporaryPaymentException.class) // Aqui se pode fazer uma conversão em casos de erros temporários para deixar a configuração mais simples e interceptar tudo que precisamos
//                        .excludes(PermanentPaymentException.class) essa configuração foi feita para testar o funcionamento, por padrão as mensagens que lançam exception são jogadas para a DLQ
                                .maxRetries(3)
                                .delay(Duration.ofSeconds(2))
                                .multiplier(2.0)
                                .maxDelay(Duration.ofSeconds(4))
                )
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build();
    }

    /// Aqui se faz a configuração do Listener do Rabbit, é por aqui que a aplicação sabe por onde se conectar ao rabbit e fazer as configurações necessárias
    ///
    /// @param configurer              Configuração do factory do broker
    /// @param connectionFactory       Conexão estabelecida entre a aplicação e o broker
    /// @param messageConverter        Conversor de Mensagens para JSON
    /// @param paymentRetryInterceptor Interceptor de retries
    /// @return Objeto do tipo {@link SimpleRabbitListenerContainerFactory} que será avaliado pelo spring ao subir para conexão
    /// @implNote O Spring faz automaticamente a ligação se o nome for "rabbitListenerContainerFactory", se não tiver esse nome pode ter erro ao subir a aplicação, caso se tenha mais de um factory
    /// @apiNote Se não for definido um {@link SimpleRabbitListenerContainerFactory} por meio dessas configurações, é possível fazer a configuração a partir do application.yaml
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter,
            StatelessRetryOperationsInterceptor paymentRetryInterceptor) {

        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        configurer.configure(factory, connectionFactory);

        factory.setMessageConverter(messageConverter);
        factory.setAdviceChain(paymentRetryInterceptor);

        return factory;
    }

    /// Aqui será feito uma interface de Callback customizada para que se tenha uma telemetria/ log global da aplicação
    ///
    /// @return {@link RabbitTemplateCustomizer}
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