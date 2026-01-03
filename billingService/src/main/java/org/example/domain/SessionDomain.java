package org.example.domain;

import org.example.entity.Session;
import org.example.entity.enums.SessionStatus;
import org.example.exception.DomainValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
public class SessionDomain {

    public void open(Session session, OffsetDateTime now) {
        session.setStatus(SessionStatus.OPEN);
        if (session.getStartedAt() == null) {
            session.setStartedAt(now);
        }
        session.setCreatedAt(now);
    }

    public void close(Session session, BigDecimal kwh, OffsetDateTime endedAt, OffsetDateTime now) {
        if (session.getStatus() == SessionStatus.CLOSED) {
            throw new DomainValidationException("Session is already CLOSED and cannot be closed again");
        }
        if (kwh != null && kwh.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainValidationException("kWh cannot be negative");
        }
        session.setStatus(SessionStatus.CLOSED);
        session.setKwh(kwh);
        session.setEndedAt(endedAt != null ? endedAt : now);
    }
}
