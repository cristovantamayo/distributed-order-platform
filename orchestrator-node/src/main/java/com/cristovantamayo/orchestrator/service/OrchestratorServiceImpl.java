package com.cristovantamayo.orchestrator.service;

import com.cristovantamayo.shared.events.InventoryResultEvent;
import com.cristovantamayo.shared.events.PaymentCommandEvent;
import com.cristovantamayo.shared.events.PaymentCommandType;
import com.cristovantamayo.shared.events.PaymentResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrchestratorServiceImpl implements OrchestratorService {

    private final OrchestratorPaymentEventProducer paymentProducer;

    @Override
    public void handleInventoryResult(InventoryResultEvent event, UUID traceId) {
        switch (event.status()) {
            case INVENTORY_RESERVED -> {
                log.info("[ORCHESTRATOR] Estoque reservado; solicitando pagamento [orderId={}, amount={}, traceId={}]",
                        event.orderId(), event.amount(), traceId);
                PaymentCommandEvent paymentCommand = PaymentCommandEvent.builder()
                        .commandType(PaymentCommandType.EXECUTE)
                        .orderId(event.orderId())
                        .amount(event.amount())
                        .build();
                paymentProducer.publishPaymentCommand(paymentCommand, traceId);
            }
            case INVENTORY_REJECTED -> log.warn(
                    "[ORCHESTRATOR] Estoque rejeitado; pedido deverá ser cancelado [orderId={}, reason={}, traceId={}]",
                    event.orderId(), event.rejectionReason(), traceId);
        }
    }

    @Override
    public void handlePaymentResult(PaymentResultEvent event, UUID traceId) {
        switch (event.status()) {
            case PAYMENT_APPROVED -> log.info(
                    "[ORCHESTRATOR] Pagamento aprovado [orderId={}, transactionId={}, traceId={}]",
                    event.orderId(), event.transactionId(), traceId);
            case PAYMENT_REJECTED -> log.warn(
                    "[ORCHESTRATOR] Pagamento recusado; compensação de estoque necessária [orderId={}, reason={}, traceId={}]",
                    event.orderId(), event.failureReason(), traceId);
            case PAYMENT_COMPENSATED -> log.info(
                    "[ORCHESTRATOR] Pagamento compensado [orderId={}, traceId={}]",
                    event.orderId(), traceId);
        }
    }
}
