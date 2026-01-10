package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.example.entity.enums.ReservationStatus;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationDTO {
    private Long id;
    private Long userId;
    private Long connectorId;
    private OffsetDateTime startTs;
    private OffsetDateTime endTs;
    private ReservationStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
