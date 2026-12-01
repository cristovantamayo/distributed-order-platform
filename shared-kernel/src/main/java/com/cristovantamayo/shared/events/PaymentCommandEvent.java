package com.cristovantamayo.shared.events;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record PaymentCommandEvent(
        @NotNull PaymentCommandType commandType,
        @NotNull UUID orderId,
        @NotNull @Positive BigDecimal amount,
        String reason
) {
}
