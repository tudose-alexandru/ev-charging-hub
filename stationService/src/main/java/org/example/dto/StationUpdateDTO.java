package org.example.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record StationUpdateDTO(
        @Size(min = 2, max = 100) // Validarea de dimensiune se aplică dacă nu e null
        String name,

        Double latitude,

        Double longitude,

        String location
) { }