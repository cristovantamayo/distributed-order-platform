package com.cristovantamayo.shared.events;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EventContractsSerializationTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void shouldRoundTripOrderCreatedEvent() {
        UUID orderId = UUID.randomUUID();
        OrderCreatedEvent original = OrderCreatedEvent.builder()
                .eventType("OrderCreated")
                .orderId(orderId)
                .items(List.of(
                        OrderCreatedEvent.Item.builder()
                                .productId("SKU-001")
                                .quantity(new BigDecimal("2"))
                                .unitPrice(new BigDecimal("49.90"))
                                .build()
                ))
                .build();

        String json = mapper.writeValueAsString(original);
        OrderCreatedEvent deserialized = mapper.readValue(json, OrderCreatedEvent.class);

        assertThat(deserialized).isEqualTo(original);
        assertThat(json).contains("\"orderId\":\"" + orderId + "\"");
    }

    @Test
    void shouldRoundTripInventoryResultEventWithEnumWireValue() {
        UUID orderId = UUID.randomUUID();
        InventoryResultEvent original = InventoryResultEvent.builder()
                .status(InventoryResultStatus.INVENTORY_RESERVED)
                .orderId(orderId)
                .amount(new BigDecimal("99.80"))
                .build();

        String json = mapper.writeValueAsString(original);
        InventoryResultEvent deserialized = mapper.readValue(json, InventoryResultEvent.class);

        assertThat(json).contains("\"status\":\"InventoryReserved\"");
        assertThat(deserialized).isEqualTo(original);
    }

    @Test
    void shouldRoundTripPaymentCommandAndResultEvents() {
        UUID orderId = UUID.randomUUID();
        PaymentCommandEvent command = PaymentCommandEvent.builder()
                .commandType(PaymentCommandType.EXECUTE)
                .orderId(orderId)
                .amount(new BigDecimal("150.00"))
                .build();

        String commandJson = mapper.writeValueAsString(command);
        assertThat(commandJson).contains("\"commandType\":\"PaymentExecute\"");
        assertThat(mapper.readValue(commandJson, PaymentCommandEvent.class)).isEqualTo(command);

        PaymentResultEvent result = PaymentResultEvent.builder()
                .status(PaymentResultStatus.PAYMENT_APPROVED)
                .orderId(orderId)
                .amount(new BigDecimal("150.00"))
                .transactionId("TX-123")
                .build();

        String resultJson = mapper.writeValueAsString(result);
        assertThat(resultJson).contains("\"status\":\"PaymentApproved\"");
        assertThat(mapper.readValue(resultJson, PaymentResultEvent.class)).isEqualTo(result);
    }
}
