package com.cristovantamayo.inventory.service;

import com.cristovantamayo.inventory.model.InventoryReservationProcessedEvent;
import com.cristovantamayo.shared.events.InventoryResultEvent;
import com.cristovantamayo.shared.messaging.MessagingHeaders;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

import static java.lang.String.format;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventProducer {

    private static final String PRODUCER_TAG = "INVENTORY >> ORCHESTRATOR";

    private final RabbitTemplate rabbitTemplate;
    private final Validator validator;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.rabbitmq.producer.inventory-exchange:inventory.events.exchange}")
    private String exchangeName;

    @Value("${app.rabbitmq.producer.inventory-routing-key:inventory.payment}")
    private String routingKey;

    public void publishInventoryResult(InventoryResultEvent event, UUID traceId) {
        validate(event);

        String messageId = UUID.randomUUID().toString();
        registerMessageEventPending(event, messageId, traceId);

        CorrelationData correlationData = new CorrelationData(messageId);
        correlationData.getFuture().whenComplete((confirm, throwable) -> {
            if (throwable != null) {
                onPublishFailed(traceId, messageId,
                        "Falha crítica de comunicação: " + throwable.getMessage(), event);
                return;
            }
            if (confirm != null) {
                if (confirm.ack()) {
                    if (correlationData.getReturned() != null) {
                        onReturnedMessage(traceId, messageId, correlationData.getReturned(), event);
                    } else {
                        onPublishConfirmed(traceId, messageId, event);
                    }
                } else {
                    onPublishFailed(traceId, messageId, confirm.reason(), event);
                }
            }
        });

        log.info("[{}] Publicando InventoryResultEvent [messageId={}, orderId={}, status={}]",
                PRODUCER_TAG, messageId, event.orderId(), event.status());

        rabbitTemplate.convertAndSend(
                exchangeName,
                routingKey,
                event,
                message -> {
                    MessageProperties props = message.getMessageProperties();
                    props.setContentType("application/json");
                    props.setMessageId(messageId);
                    props.setHeader(MessagingHeaders.TRACE_ID, traceId.toString());
                    props.setHeader(MessagingHeaders.EVENT_TYPE, event.status().getEventType());
                    props.setHeader(MessagingHeaders.EVENT_VERSION, MessagingHeaders.CURRENT_VERSION);
                    return message;
                },
                correlationData
        );
    }

    private void registerMessageEventPending(InventoryResultEvent payload, String messageId, UUID traceId) {
        eventPublisher.publishEvent(InventoryReservationProcessedEvent.builder()
                .traceId(traceId)
                .messageId(messageId)
                .correlationId(messageId)
                .routingKey(routingKey)
                .orderId(payload.orderId())
                .result(payload.status())
                .build());
    }

    private void validate(InventoryResultEvent event) {
        Set<ConstraintViolation<InventoryResultEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    private void onPublishConfirmed(UUID traceId, String messageId, InventoryResultEvent event) {
        log.info("[{}] Publicação confirmada pela Exchange [messageId={}, orderId={}]",
                PRODUCER_TAG, messageId, event.orderId());

        eventPublisher.publishEvent(InventoryReservationProcessedEvent.builder()
                .traceId(traceId)
                .messageId(messageId)
                .correlationId(messageId)
                .orderId(event.orderId())
                .result(event.status())
                .routingKey(routingKey)
                .applyRollback(false)
                .build());
    }

    private void onPublishFailed(UUID traceId, String messageId, String reason, InventoryResultEvent event) {
        log.error("[{}] Falha ao publicar [messageId={}, orderId={}, reason={}]",
                PRODUCER_TAG, messageId, event.orderId(), reason);

        eventPublisher.publishEvent(InventoryReservationProcessedEvent.builder()
                .traceId(traceId)
                .correlationId(messageId)
                .messageId(messageId)
                .orderId(event.orderId())
                .result(event.status())
                .messageError(reason)
                .routingKey(routingKey)
                .applyRollback(true)
                .build());
    }

    private void onReturnedMessage(UUID traceId, String messageId,
                                   @Nullable ReturnedMessage returned, InventoryResultEvent event) {
        String detail = returned != null
                ? format("Exchange=%s | RoutingKey=%s | Reply=%s",
                        returned.getExchange(), returned.getRoutingKey(), returned.getReplyText())
                : "sem detalhes";

        log.error("[{}] Mensagem devolvida sem rota [messageId={}, orderId={}, {}]",
                PRODUCER_TAG, messageId, event.orderId(), detail);

        eventPublisher.publishEvent(InventoryReservationProcessedEvent.builder()
                .traceId(traceId)
                .correlationId(messageId)
                .messageId(messageId)
                .orderId(event.orderId())
                .result(event.status())
                .routingKey(returned != null ? returned.getRoutingKey() : routingKey)
                .messageError(detail)
                .applyRollback(true)
                .build());
    }
}
