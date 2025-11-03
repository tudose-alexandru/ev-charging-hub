package org.example.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record QuoteDTO(
    @NotNull BigDecimal amnount
) { }
