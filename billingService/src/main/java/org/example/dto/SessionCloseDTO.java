package org.example.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record SessionCloseDTO (
    @NotNull Long id,
    @NotNull BigDecimal kwh,
    @NotNull OffsetDateTime endedAt
) { }
