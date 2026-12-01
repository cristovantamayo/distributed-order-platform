package com.cristovantamayo.payment.service;

import com.cristovantamayo.shared.events.PaymentCommandEvent;

import java.util.UUID;

public interface PaymentService {
    void processPaymentCommand(PaymentCommandEvent command, UUID traceId);
}
