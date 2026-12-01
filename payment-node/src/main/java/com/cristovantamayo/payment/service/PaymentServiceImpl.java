package com.cristovantamayo.payment.service;

import com.cristovantamayo.shared.events.PaymentCommandEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    @Override
    public void processPaymentCommand(PaymentCommandEvent command, UUID traceId) {
        log.info("[PAYMENT] Comando recebido para processamento [orderId={}, commandType={}, amount={}, traceId={}]",
                command.orderId(), command.commandType(), command.amount(), traceId);
    }
}
