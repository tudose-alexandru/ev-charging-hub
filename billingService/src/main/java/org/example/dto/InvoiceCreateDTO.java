package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record InvoiceCreateDTO(
    @NotNull @Positive BigDecimal amount,
    @NotNull @NotBlank String provider,
    @NotNull @NotBlank String payload
) { }
