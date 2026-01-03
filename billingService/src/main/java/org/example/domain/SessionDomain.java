package org.example.domain;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.Session;
import org.example.entity.enums.SessionStatus;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@Slf4j
public class SessionDomain {

    public void open(Session session, OffsetDateTime now) {
        log.debug("Domain: Opening session for reservation ID: {}", session.getReservationId());
        session.setStatus(SessionStatus.OPEN);
        if (session.getStartedAt() == null) {
            session.setStartedAt(now);
        }
        session.setCreatedAt(now);
    }

    public void close(Session session, BigDecimal kwh, OffsetDateTime endedAt, OffsetDateTime now) {
        log.debug("Domain: Closing session ID: {} with kWh: {}", session.getId(), kwh);
        if (session.getStatus() == SessionStatus.CLOSED) {
            log.warn("Domain: Cannot close already CLOSED session ID: {}", session.getId());
            throw new DomainValidationException("Session is already CLOSED and cannot be closed again");
        }
        if (kwh != null && kwh.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Domain: Negative kWh: {} for session ID: {}", kwh, session.getId());
            throw new DomainValidationException("kWh cannot be negative");
        }
        session.setStatus(SessionStatus.CLOSED);
        session.setKwh(kwh);
        session.setEndedAt(endedAt != null ? endedAt : now);
    }
}
