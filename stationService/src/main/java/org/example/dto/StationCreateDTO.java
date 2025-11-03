package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record StationCreateDTO(
        @NotBlank
        @Size(min = 2, max = 100)
        String name,

        @NotNull
        Double latitude,

        @NotNull
        Double longitude,

        @NotBlank
        String location
) { }