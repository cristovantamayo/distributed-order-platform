package com.cristovantamayo.shared.events;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum InventoryResultStatus {
    INVENTORY_RESERVED("InventoryReserved"),
    INVENTORY_REJECTED("InventoryRejected");

    @JsonValue
    private final String eventType;

    @JsonCreator
    public static InventoryResultStatus fromEventType(String eventType) {
        return Arrays.stream(values())
                .filter(status -> status.getEventType().equals(eventType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown inventory status: " + eventType));
    }
}
