package com.cristovantamayo.inventory.model;

import com.cristovantamayo.shared.events.InventoryResultStatus;
import lombok.Builder;

import java.util.UUID;

@Builder
public record InventoryReservationProcessedEvent(
        UUID traceId,
        String correlationId,
        String messageId,
        UUID orderId,
        String routingKey,
        String messageError,
        InventoryResultStatus result,
        InventoryRejectionReason rejectionReason,
        boolean applyRollback
) {}
