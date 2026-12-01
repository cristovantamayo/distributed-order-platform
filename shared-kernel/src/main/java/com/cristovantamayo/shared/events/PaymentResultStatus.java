package com.cristovantamayo.shared.events;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum PaymentResultStatus {
    PAYMENT_APPROVED("PaymentApproved"),
    PAYMENT_REJECTED("PaymentRejected"),
    PAYMENT_COMPENSATED("PaymentCompensated");

    @JsonValue
    private final String eventType;

    @JsonCreator
    public static PaymentResultStatus fromEventType(String eventType) {
        return Arrays.stream(values())
                .filter(status -> status.getEventType().equals(eventType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown payment result status: " + eventType));
    }
}
