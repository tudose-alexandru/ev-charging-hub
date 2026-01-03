package org.example.domain;

import org.example.entity.PaymentAttempt;
import org.example.entity.enums.PaymentStatus;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
public class PaymentDomain {

    public PaymentAttempt createSuccessAttempt(Long invoiceId, BigDecimal amount, String provider, String payload, OffsetDateTime now) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainValidationException("Payment amount cannot be negative");
        }
        return PaymentAttempt.builder()
                .invoiceId(invoiceId)
                .amount(amount)
                .provider(provider)
                .payload(payload)
                .status(PaymentStatus.SUCCESS)
                .createdAt(now)
                .build();
    }
}
