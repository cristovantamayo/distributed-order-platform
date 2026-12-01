package com.cristovantamayo.orchestrator.model;

import com.cristovantamayo.shared.events.PaymentCommandEvent;
import lombok.Builder;

import java.util.UUID;

@Builder
public record OrchestratorToPaymentEvent(
        UUID traceId,
        String messageId,
        String correlationId,
        PaymentCommandEvent body,
        String routingKey,
        String messageError,
        boolean applyRollback) {}
