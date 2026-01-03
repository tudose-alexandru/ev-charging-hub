package org.example.domain;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.PaymentAttempt;
import org.example.entity.enums.PaymentStatus;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@Slf4j
public class PaymentDomain {

    public PaymentAttempt createSuccessAttempt(Long invoiceId, BigDecimal amount, String provider, String payload, OffsetDateTime now) {
        log.debug("Domain: Creating success payment attempt for invoice: {}, amount: {}", invoiceId, amount);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Domain: Invalid payment amount: {} for invoice: {}", amount, invoiceId);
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
