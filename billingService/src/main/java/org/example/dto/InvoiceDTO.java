package org.example.dto;

import lombok.Builder;
import org.example.entity.enums.InvoiceStatus;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Builder
public record InvoiceDTO(
        Long id,
        Long sessionId,
        BigDecimal amount,
        String currency,
        InvoiceStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime endedAt,
        Long version,
        List<InvoiceLineDTO> lines
) { }
