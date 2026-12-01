package com.cristovantamayo.inventory.service;

import com.cristovantamayo.shared.events.OrderCreatedEvent;
import com.cristovantamayo.shared.messaging.MessagingHeaders;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@AllArgsConstructor
public class InventoryListener {

    private final InventoryService service;

    @RabbitListener(
            containerFactory = "inventoryRabbitListenerContainerFactory",
            bindings = @QueueBinding(
                    value = @Queue(
                            value = "${app.rabbitmq.consumer.order-queue:inventory.order-created.queue}",
                            durable = "true"
                    ),
                    exchange = @Exchange(
                            value = "${app.rabbitmq.consumer.order-exchange:orders.events.exchange}",
                            type = ExchangeTypes.TOPIC
                    ),
                    key = "${app.rabbitmq.consumer.order-routing-key:orders.created}"
            )
    )
    public void consumeOrderMessage(OrderCreatedEvent event, Message message) {
        MessageProperties props = message.getMessageProperties();
        Object rawTraceId = props.getHeaders().get(MessagingHeaders.TRACE_ID);
        UUID traceId = rawTraceId != null ? UUID.fromString(rawTraceId.toString()) : UUID.randomUUID();

        log.info("[INVENTORY] OrderCreatedEvent recebido [orderId={}, traceId={}, items={}]",
                event.orderId(), traceId, event.items().size());

        service.sendOrchestratorMessage(event, traceId);
    }
}
