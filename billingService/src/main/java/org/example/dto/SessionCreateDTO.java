package org.example.dto;

import lombok.Builder;
import jakarta.validation.constraints.NotNull;

@Builder
public record SessionCreateDTO(
        @NotNull Long reservationId,
        @NotNull Long connectorId
) { }
