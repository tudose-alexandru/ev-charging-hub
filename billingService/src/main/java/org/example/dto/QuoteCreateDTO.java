package org.example.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record QuoteCreateDTO(
    @NotNull @NotBlank String connectorType,
    @Min(0) @Max(23) short hour,
    @NotNull @PositiveOrZero BigDecimal kwh
) { }
