package com.cristovantamayo.orchestrator.config;

import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("orchestrator")
public class OrchestratorMessagingFactoryConfig {

    @Bean(name = "orchestratorMessageConverter")
    public JacksonJsonMessageConverter orchestratorMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean(name = "orchestratorRabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory orchestratorRabbitListenerContainerFactory(
            @Qualifier("consumerConnectionFactory") ConnectionFactory connectionFactory,
            @Qualifier("orchestratorMessageConverter") JacksonJsonMessageConverter messageConverter) {

        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setPhase(Integer.MAX_VALUE);
        factory.setConcurrentConsumers(1);

        return factory;
    }
}
