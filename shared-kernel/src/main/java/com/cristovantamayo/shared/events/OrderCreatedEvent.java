package com.cristovantamayo.shared.events;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Builder
public record OrderCreatedEvent(
        @NotBlank String eventType,
        @NotNull UUID orderId,
        @NotEmpty @Valid List<Item> items
) {

    @Builder
    public record Item(
            @NotBlank String productId,
            @NotNull @Positive BigDecimal quantity,
            @NotNull @Positive BigDecimal unitPrice
    ) {
    }
}
