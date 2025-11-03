package org.example.service.interfaces;

import org.example.entity.PaymentAttempt;

import java.math.BigDecimal;

public interface IPaymentService {
    PaymentAttempt payInvoice(Long invoiceId, BigDecimal amount, String provider, String payload);
}
