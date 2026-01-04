package org.example.domain;

import org.example.entity.PaymentAttempt;
import org.example.entity.enums.PaymentStatus;
import org.example.exception.DomainValidationException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.*;

class PaymentDomainTest {

    private final PaymentDomain domain = new PaymentDomain();

    @Test
    void createSuccessAttempt_ShouldReturnValidAttempt() {
        OffsetDateTime now = OffsetDateTime.now();
        PaymentAttempt attempt = domain.createSuccessAttempt(1L, BigDecimal.TEN, "STRIPE", "payload", now);
        
        assertEquals(1L, attempt.getInvoiceId());
        assertEquals(BigDecimal.TEN, attempt.getAmount());
        assertEquals("STRIPE", attempt.getProvider());
        assertEquals("payload", attempt.getPayload());
        assertEquals(PaymentStatus.SUCCESS, attempt.getStatus());
        assertEquals(now, attempt.getCreatedAt());
    }

    @Test
    void createSuccessAttempt_ShouldThrow_WhenAmountNegative() {
        assertThrows(DomainValidationException.class, () -> 
            domain.createSuccessAttempt(1L, new BigDecimal("-1"), "STRIPE", "payload", OffsetDateTime.now())
        );
    }
}
