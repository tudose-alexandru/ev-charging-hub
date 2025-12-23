package org.example.dto;

import lombok.Builder;
import org.example.entity.enums.SessionStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record SessionDTO(
        @NotNull Long reservationId,
        @NotNull Long connectorId,
        @NotNull BigDecimal kwh,
        @NotNull OffsetDateTime startedAt,
        OffsetDateTime endedAt,
        @NotNull SessionStatus status
) { }
