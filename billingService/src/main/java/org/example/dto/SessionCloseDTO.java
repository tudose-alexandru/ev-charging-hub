package org.example.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record SessionCloseDTO (
    @NotNull @PositiveOrZero BigDecimal kwh,
    @NotNull OffsetDateTime endedAt
) { }
