package org.example.domain;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.ReservationEntity;
import org.example.entity.enums.ReservationStatus;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@Slf4j
public class ReservationDomain {

    public ReservationEntity create(Long userId, Long connectorId, OffsetDateTime startTs, OffsetDateTime endTs) {
        log.debug("Domain: Creating reservation entity for user: {}, connector: {}", userId, connectorId);

        validateTimeslot(startTs, endTs);

        ReservationEntity entity = new ReservationEntity();
        entity.setUserId(userId);
        entity.setConnectorId(connectorId);
        entity.setStartTs(startTs);
        entity.setEndTs(endTs);
        entity.setStatus(ReservationStatus.PENDING);
        entity.setCreatedAt(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());

        return entity;
    }

    public void cancel(ReservationEntity reservation) {
        log.debug("Domain: Attempting to cancel reservation ID: {} (Current Status: {})",
                reservation.getId(), reservation.getStatus());

        if (ReservationStatus.CANCELLED.equals(reservation.getStatus())) {
            log.warn("Domain: Cancel rejected. Reservation {} is already CANCELLED", reservation.getId());
            throw new DomainValidationException("Reservation is already cancelled");
        }

        // Dacă ai statusul COMPLETED, decomentează liniile de mai jos:
        /*
        if (ReservationStatus.COMPLETED.equals(reservation.getStatus())) {
            log.warn("Domain: Cannot cancel COMPLETED reservation {}", reservation.getId());
            throw new DomainValidationException("Cannot cancel a completed reservation");
        }
        */

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setUpdatedAt(OffsetDateTime.now());
        log.info("Domain: Reservation {} marked as CANCELLED", reservation.getId());
    }

    public void validateTimeslot(OffsetDateTime startTs, OffsetDateTime endTs) {
        log.trace("Domain: Validating timeslot check {} - {}", startTs, endTs);

        if (startTs == null || endTs == null) {
            throw new DomainValidationException("Start and End times are required");
        }
        if (startTs.isAfter(endTs)) {
            log.warn("Domain: Invalid timeslot - Start {} is after End {}", startTs, endTs);
            throw new DomainValidationException("Start time must be before end time");
        }
        if (startTs.isBefore(OffsetDateTime.now().minusMinutes(1))) {
            // Opțional: nu permitem rezervari in trecut (cu o mică marja de eroare)
            // log.warn("Domain: Invalid timeslot - Start {} is in the past", startTs);
        }
    }
}