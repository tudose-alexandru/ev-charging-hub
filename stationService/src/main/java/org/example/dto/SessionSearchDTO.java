package org.example.dto;

import lombok.Builder;
import java.util.List;

@Builder
public record SessionSearchDTO(
        List<Long> connectorIds
) {}
