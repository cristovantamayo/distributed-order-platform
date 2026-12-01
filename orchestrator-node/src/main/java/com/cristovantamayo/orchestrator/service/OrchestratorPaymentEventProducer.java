package com.cristovantamayo.orchestrator.service;

import com.cristovantamayo.orchestrator.model.OrchestratorToPaymentEvent;
import com.cristovantamayo.shared.events.PaymentCommandEvent;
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
public class OrchestratorPaymentEventProducer {

    private static final String PRODUCER_TAG = "ORCHESTRATOR >> PAYMENT";

    private final RabbitTemplate rabbitTemplate;
    private final Validator validator;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.rabbitmq.producer.orchestrator-exchange:orchestrator.events.exchange}")
    private String exchangeName;

    @Value("${app.rabbitmq.producer.payment.orchestrator-routing-key:payment.execute}")
    private String routingKey;

    public void publishPaymentCommand(PaymentCommandEvent command, UUID traceId) {
        validate(command);

        String messageId = UUID.randomUUID().toString();
        registerMessageEventPending(command, messageId, traceId);

        CorrelationData correlationData = new CorrelationData(messageId);
        correlationData.getFuture().whenComplete((confirm, throwable) -> {
            if (throwable != null) {
                onPublishFailed(traceId, messageId,
                        "Falha crítica de comunicação: " + throwable.getMessage(), command);
                return;
            }
            if (confirm != null) {
                if (confirm.ack()) {
                    if (correlationData.getReturned() != null) {
                        onReturnedMessage(traceId, messageId, correlationData.getReturned(), command);
                    } else {
                        onPublishConfirmed(traceId, messageId, command);
                    }
                } else {
                    onPublishFailed(traceId, messageId, confirm.reason(), command);
                }
            }
        });

        log.info("[{}] Publicando PaymentCommandEvent [messageId={}, orderId={}, commandType={}]",
                PRODUCER_TAG, messageId, command.orderId(), command.commandType());

        rabbitTemplate.convertAndSend(
                exchangeName,
                routingKey,
                command,
                message -> {
                    MessageProperties props = message.getMessageProperties();
                    props.setContentType("application/json");
                    props.setMessageId(messageId);
                    props.setHeader(MessagingHeaders.TRACE_ID, traceId.toString());
                    props.setHeader(MessagingHeaders.EVENT_TYPE, command.commandType().getEventType());
                    props.setHeader(MessagingHeaders.EVENT_VERSION, MessagingHeaders.CURRENT_VERSION);
                    return message;
                },
                correlationData
        );
    }

    private void registerMessageEventPending(PaymentCommandEvent command, String messageId, UUID traceId) {
        eventPublisher.publishEvent(OrchestratorToPaymentEvent.builder()
                .traceId(traceId)
                .messageId(messageId)
                .correlationId(messageId)
                .routingKey(routingKey)
                .body(command)
                .build());
    }

    private void validate(PaymentCommandEvent command) {
        Set<ConstraintViolation<PaymentCommandEvent>> violations = validator.validate(command);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    private void onPublishConfirmed(UUID traceId, String messageId, PaymentCommandEvent command) {
        log.info("[{}] Publicação confirmada pela Exchange [messageId={}, orderId={}]",
                PRODUCER_TAG, messageId, command.orderId());

        eventPublisher.publishEvent(OrchestratorToPaymentEvent.builder()
                .traceId(traceId)
                .messageId(messageId)
                .correlationId(messageId)
                .body(command)
                .routingKey(routingKey)
                .applyRollback(false)
                .build());
    }

    private void onPublishFailed(UUID traceId, String messageId, String reason, PaymentCommandEvent command) {
        log.error("[{}] Falha ao publicar [messageId={}, orderId={}, reason={}]",
                PRODUCER_TAG, messageId, command.orderId(), reason);

        eventPublisher.publishEvent(OrchestratorToPaymentEvent.builder()
                .traceId(traceId)
                .messageId(messageId)
                .correlationId(messageId)
                .messageError(reason)
                .body(command)
                .routingKey(routingKey)
                .applyRollback(true)
                .build());
    }

    private void onReturnedMessage(UUID traceId, String messageId,
                                   @Nullable ReturnedMessage returned, PaymentCommandEvent command) {
        String detail = returned != null
                ? format("Exchange=%s | RoutingKey=%s | Reply=%s",
                        returned.getExchange(), returned.getRoutingKey(), returned.getReplyText())
                : "sem detalhes";

        log.error("[{}] Mensagem devolvida sem rota [messageId={}, orderId={}, {}]",
                PRODUCER_TAG, messageId, command.orderId(), detail);

        eventPublisher.publishEvent(OrchestratorToPaymentEvent.builder()
                .traceId(traceId)
                .messageId(messageId)
                .correlationId(messageId)
                .body(command)
                .routingKey(returned != null ? returned.getRoutingKey() : routingKey)
                .messageError(detail)
                .applyRollback(true)
                .build());
    }
}
