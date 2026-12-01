package com.cristovantamayo.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.ClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

@Slf4j
@Configuration
public class RabbitMQConfig {

    @Value("${spring.rabbitmq.host:localhost}")
    private String host;

    @Value("${spring.rabbitmq.port:5672}")
    private int port;

    @Value("${spring.rabbitmq.username:guest}")
    private String username;

    @Value("${spring.rabbitmq.password:guest}")
    private String password;

    @Value("${spring.rabbitmq.cache.channel.size:25}")
    private int channelCacheSize;

    @Value("${spring.rabbitmq.cache.channel.checkout-timeout:5000ms}")
    private Duration channelCheckoutTimeout;

    @Bean
    public JacksonJsonMessageConverter messageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setClassMapper(new ClassMapper() {
            @Override
            public void fromClass(Class<?> clazz, MessageProperties properties) {
                // Kept empty to strip out __TypeId__ and decouple contracts from Java FQCNs
            }

            @Override
            public Class<?> toClass(MessageProperties properties) {
                return Object.class;
            }
        });
        return converter;
    }

    private CachingConnectionFactory baseConnectionFactory() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(host, port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        connectionFactory.setChannelCacheSize(channelCacheSize);
        connectionFactory.setChannelCheckoutTimeout(channelCheckoutTimeout.toMillis());
        return connectionFactory;
    }

    // --- FÁBRICA EXCLUSIVA DO PRODUTOR (RABBIT TEMPLATE) ---
    @Primary
    @Bean(name = "producerConnectionFactory")
    public ConnectionFactory producerConnectionFactory() {
        CachingConnectionFactory connectionFactory = baseConnectionFactory();
        connectionFactory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        connectionFactory.setPublisherReturns(true);
        return connectionFactory;
    }

    // --- FÁBRICA EXCLUSIVA DOS CONSUMIDORES (LISTENERS) ---
    @Bean(name = "consumerConnectionFactory")
    public ConnectionFactory consumerConnectionFactory() {
        CachingConnectionFactory connectionFactory = baseConnectionFactory();
        connectionFactory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.NONE);
        connectionFactory.setPublisherReturns(false);
        return connectionFactory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(@Qualifier("producerConnectionFactory") ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        rabbitTemplate.setMandatory(true);

        rabbitTemplate.setReturnsCallback(returned -> log.error(
                "[MESSAGE BROKER] Mensagem devolvida! replyCode={}, replyText={}, exchange={}, routingKey={}",
                returned.getReplyCode(),
                returned.getReplyText(),
                returned.getExchange(),
                returned.getRoutingKey()
        ));

        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            String messageId = correlationData != null ? correlationData.getId() : "N/A";
            if (ack) {
                log.debug("[MESSAGE BROKER] Mensagem entregue à Exchange com sucesso [messageId={}]", messageId);
            } else {
                log.error("[MESSAGE BROKER] Exchange rejeitou a mensagem [messageId={}, cause={}]", messageId, cause);
            }
        });

        return rabbitTemplate;
    }
}
