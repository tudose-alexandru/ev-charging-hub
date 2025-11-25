package org.example.dto;

import lombok.Builder;
import org.example.entity.enums.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Builder
public record PaymentAttemptDTO(
        @NotNull PaymentStatus status,
        @NotNull BigDecimal amount,
        @NotNull @NotBlank String provider,
        @NotNull @NotBlank String payload
) { }
