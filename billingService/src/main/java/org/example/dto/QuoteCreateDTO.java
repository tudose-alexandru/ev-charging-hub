package org.example.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record QuoteCreateDTO(
    @NotNull String connectorType,
    @NotNull short hour,
    @NotNull BigDecimal kwh
) { }
