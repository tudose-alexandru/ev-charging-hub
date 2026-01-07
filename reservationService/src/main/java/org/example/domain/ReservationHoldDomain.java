package org.example.domain;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.ReservationHoldEntity;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@Slf4j
public class ReservationHoldDomain {

    private static final int DEFAULT_HOLD_MINUTES = 15;

    public ReservationHoldEntity create(Long userId, Long connectorId, OffsetDateTime startTs, OffsetDateTime endTs) {
        log.debug("Domain: Creating hold - User: {}, Connector: {}, Interval: {} - {}", userId, connectorId, startTs, endTs);

        validateTimeslot(startTs, endTs);

        ReservationHoldEntity entity = new ReservationHoldEntity();
        entity.setUserId(userId);
        entity.setConnectorId(connectorId);
        entity.setStartTs(startTs);
        entity.setEndTs(endTs);
        // Regula de business: setam expirarea automat
        entity.setExpiresAt(OffsetDateTime.now().plusMinutes(DEFAULT_HOLD_MINUTES));

        return entity;
    }

    public void validateTimeslot(OffsetDateTime startTs, OffsetDateTime endTs) {
        if (startTs == null || endTs == null) {
            throw new DomainValidationException("Start and End times are required for a hold");
        }
        if (startTs.isAfter(endTs)) {
            log.warn("Domain: Invalid hold timeslot - Start {} is after End {}", startTs, endTs);
            throw new DomainValidationException("Start time must be before end time");
        }
        if (startTs.isBefore(OffsetDateTime.now().minusMinutes(1))) {
            log.warn("Domain: Hold start time {} is in the past", startTs);
            // Putem arunca eroare sau doar warning, depinde de strictete
        }
    }
}