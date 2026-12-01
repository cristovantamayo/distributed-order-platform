package com.cristovantamayo.payment.config;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("payment")
public class PaymentMessagingFactoryConfig {

    @Bean(name = "paymentMessageConverter")
    public JacksonJsonMessageConverter paymentMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean(name = "paymentRabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory paymentRabbitListenerContainerFactory(
            @Qualifier("consumerConnectionFactory") ConnectionFactory connectionFactory,
            @Qualifier("paymentMessageConverter") JacksonJsonMessageConverter messageConverter) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setPhase(Integer.MAX_VALUE);
        factory.setConcurrentConsumers(1);

        return factory;
    }
}
