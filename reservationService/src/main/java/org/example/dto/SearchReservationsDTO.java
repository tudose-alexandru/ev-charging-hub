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
public class SearchReservationsDTO {
    private Long userId;
    private Long connectorId;
    private ReservationStatus status;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
}