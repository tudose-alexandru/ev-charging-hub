package org.example.dto;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record InvoiceLineDTO(
        Long id,
        Long invoiceId,
        Short hour,
        BigDecimal kwh,
        BigDecimal pricePerKwh,
        BigDecimal lineAmount
) { }
