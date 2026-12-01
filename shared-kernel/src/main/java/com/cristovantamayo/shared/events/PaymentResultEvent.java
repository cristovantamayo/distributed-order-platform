package com.cristovantamayo.shared.events;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record PaymentResultEvent(
        @NotNull PaymentResultStatus status,
        @NotNull UUID orderId,
        BigDecimal amount,
        String transactionId,
        String failureReason
) {
}
