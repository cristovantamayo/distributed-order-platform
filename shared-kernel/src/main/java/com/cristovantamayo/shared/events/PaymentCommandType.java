package com.cristovantamayo.shared.events;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum PaymentCommandType {
    EXECUTE("PaymentExecute"),
    COMPENSATE("PaymentCompensate");

    @JsonValue
    private final String eventType;

    @JsonCreator
    public static PaymentCommandType fromEventType(String eventType) {
        return Arrays.stream(values())
                .filter(type -> type.getEventType().equals(eventType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown payment command type: " + eventType));
    }
}
