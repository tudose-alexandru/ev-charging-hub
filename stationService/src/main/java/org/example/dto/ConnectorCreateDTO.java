package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record ConnectorCreateDTO(
        @NotBlank
        String type
) { }