package org.example.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record InvoiceCreateDTO(
    @NotNull BigDecimal amount,
    @NotNull String provider,
    @NotNull String payload
) { }
