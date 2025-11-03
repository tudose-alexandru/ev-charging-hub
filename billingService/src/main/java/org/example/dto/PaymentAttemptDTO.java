package org.example.dto;

import lombok.Builder;
import org.example.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record PaymentAttemptDTO(
        Long id,
        Long invoiceId,
        PaymentStatus status,
        BigDecimal amount,
        String provider,
        String payload,
        OffsetDateTime createdAt
) { }
