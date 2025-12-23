package org.example.dto;

import lombok.Builder;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Builder
public record InvoiceLineDTO(
        @NotNull Short hour,
        @NotNull BigDecimal kwh,
        @NotNull BigDecimal pricePerKwh,
        @NotNull BigDecimal lineAmount
) { }
