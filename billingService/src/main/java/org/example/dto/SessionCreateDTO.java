package org.example.dto;

import lombok.Builder;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Builder
public record SessionCreateDTO(
        @NotNull @Positive Long reservationId,
        @NotNull @Positive Long connectorId
) { }
