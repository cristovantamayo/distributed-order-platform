package com.cristovantamayo.orchestrator.service;

import com.cristovantamayo.shared.events.InventoryResultEvent;
import com.cristovantamayo.shared.events.PaymentResultEvent;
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
public class OrchestratorListener {

    private final OrchestratorService service;

    @RabbitListener(
            containerFactory = "orchestratorRabbitListenerContainerFactory",
            bindings = @QueueBinding(
                    value = @Queue(
                            value = "${app.rabbitmq.consumer.inventory-queue:inventory.orchestrator.queue}",
                            durable = "true"
                    ),
                    exchange = @Exchange(
                            value = "${app.rabbitmq.consumer.inventory-exchange:inventory.events.exchange}",
                            type = ExchangeTypes.TOPIC
                    ),
                    key = "${app.rabbitmq.consumer.inventory-routing-key:inventory.payment}"
            )
    )
    public void onInventoryResult(InventoryResultEvent event, Message message) {
        UUID traceId = extractTraceId(message.getMessageProperties());
        log.info("[ORCHESTRATOR] InventoryResultEvent recebido [orderId={}, status={}, traceId={}]",
                event.orderId(), event.status(), traceId);
        service.handleInventoryResult(event, traceId);
    }

    @RabbitListener(
            containerFactory = "orchestratorRabbitListenerContainerFactory",
            bindings = @QueueBinding(
                    value = @Queue(
                            value = "${app.rabbitmq.consumer.payment-queue:payment.orchestrator.queue}",
                            durable = "true"
                    ),
                    exchange = @Exchange(
                            value = "${app.rabbitmq.consumer.payment-exchange:payment.events.exchange}",
                            type = ExchangeTypes.TOPIC
                    ),
                    key = "${app.rabbitmq.consumer.payment-routing-key:payment.result}"
            )
    )
    public void onPaymentResult(PaymentResultEvent event, Message message) {
        UUID traceId = extractTraceId(message.getMessageProperties());
        log.info("[ORCHESTRATOR] PaymentResultEvent recebido [orderId={}, status={}, traceId={}]",
                event.orderId(), event.status(), traceId);
        service.handlePaymentResult(event, traceId);
    }

    private UUID extractTraceId(MessageProperties props) {
        Object rawTraceId = props.getHeaders().get(MessagingHeaders.TRACE_ID);
        return rawTraceId != null ? UUID.fromString(rawTraceId.toString()) : UUID.randomUUID();
    }
}
