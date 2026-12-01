package com.cristovantamayo.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RabbitMQConfigTest {

    @Test
    void messageConverterShouldStripTypeIdHeaderForContractDecoupling() {
        RabbitMQConfig config = new RabbitMQConfig();
        JacksonJsonMessageConverter converter = config.messageConverter();

        MessageProperties props = new MessageProperties();
        Message message = converter.toMessage(Map.of("orderId", "123", "status", "InventoryReserved"), props);

        assertThat(message.getMessageProperties().getHeaders()).doesNotContainKey("__TypeId__");
        assertThat(new String(message.getBody())).contains("InventoryReserved");
    }
}
