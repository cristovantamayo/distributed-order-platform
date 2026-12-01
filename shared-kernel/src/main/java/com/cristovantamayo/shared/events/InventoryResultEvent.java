package com.cristovantamayo.shared.events;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record InventoryResultEvent(
        @NotNull InventoryResultStatus status,
        @NotNull UUID orderId,
        @NotNull BigDecimal amount,
        String rejectionReason
) {
}
