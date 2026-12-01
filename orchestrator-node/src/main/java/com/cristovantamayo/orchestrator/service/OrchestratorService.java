package com.cristovantamayo.orchestrator.service;

import com.cristovantamayo.shared.events.InventoryResultEvent;
import com.cristovantamayo.shared.events.PaymentResultEvent;

import java.util.UUID;

public interface OrchestratorService {
    void handleInventoryResult(InventoryResultEvent event, UUID traceId);
    void handlePaymentResult(PaymentResultEvent event, UUID traceId);
}
