package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationAuditDTO {
    private Long id;
    private Long reservationId;
    private String oldStatus;
    private String newStatus;
    private OffsetDateTime changedAt;
}