package org.example.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.example.entity.enums.ConnectorStatus;

@Builder
public record ConnectorStatusUpdateDTO(
        @NotNull
        ConnectorStatus status
) { }