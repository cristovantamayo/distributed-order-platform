package com.cristovantamayo.payment.service;

import com.cristovantamayo.shared.events.PaymentCommandEvent;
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
public class PaymentListener {

    private final PaymentService service;

    @RabbitListener(
            containerFactory = "paymentRabbitListenerContainerFactory",
            bindings = @QueueBinding(
                    value = @Queue(
                            value = "${app.rabbitmq.payment.consumer.execute-queue:orchestrator.payment.queue}",
                            durable = "true"
                    ),
                    exchange = @Exchange(
                            value = "${app.rabbitmq.payment.consumer.orchestrator-exchange:orchestrator.events.exchange}",
                            type = ExchangeTypes.TOPIC
                    ),
                    key = "${app.rabbitmq.payment.consumer.execute-routing-key:payment.execute}"
            )
    )
    public void onPaymentCommand(PaymentCommandEvent command, Message message) {
        MessageProperties props = message.getMessageProperties();
        Object rawTraceId = props.getHeaders().get(MessagingHeaders.TRACE_ID);
        UUID traceId = rawTraceId != null ? UUID.fromString(rawTraceId.toString()) : UUID.randomUUID();

        log.info("[PAYMENT] PaymentCommandEvent recebido [orderId={}, commandType={}, traceId={}]",
                command.orderId(), command.commandType(), traceId);

        service.processPaymentCommand(command, traceId);
    }
}
