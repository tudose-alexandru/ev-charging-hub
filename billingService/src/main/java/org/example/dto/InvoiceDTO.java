package org.example.dto;

import lombok.Builder;
import org.example.entity.enums.InvoiceStatus;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Builder
public record InvoiceDTO(
        @NotNull BigDecimal amount,
        @NotNull String currency,
        @NotNull InvoiceStatus status,
        OffsetDateTime endedAt,
        List<InvoiceLineDTO> lines
) { }
