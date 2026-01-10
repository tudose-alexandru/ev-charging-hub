package org.example.dto;

import lombok.Builder;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record SessionDTO(
        Long id,
        Long reservationId,
        Long connectorId,
        BigDecimal kwh,
        OffsetDateTime startedAt,
        OffsetDateTime endedAt,
        String status
) {}
