package org.example.domain;

import org.example.entity.Session;
import org.example.entity.enums.SessionStatus;
import org.example.exception.DomainValidationException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import static org.junit.jupiter.api.Assertions.*;

class SessionDomainTest {

    private final SessionDomain domain = new SessionDomain();

    @Test
    void open_ShouldSetStatusAndTimes() {
        Session session = new Session();
        session.setReservationId(100L);
        OffsetDateTime now = OffsetDateTime.now();
        
        domain.open(session, now);
        
        assertEquals(SessionStatus.OPEN, session.getStatus());
        assertEquals(now, session.getStartedAt());
        assertEquals(now, session.getCreatedAt());
    }

    @Test
    void close_ShouldSetStatusAndKwh() {
        Session session = new Session();
        session.setStatus(SessionStatus.OPEN);
        OffsetDateTime endedAt = OffsetDateTime.now();
        OffsetDateTime now = endedAt.plusMinutes(1);
        BigDecimal kwh = new BigDecimal("15.5");
        
        domain.close(session, kwh, endedAt, now);
        
        assertEquals(SessionStatus.CLOSED, session.getStatus());
        assertEquals(kwh, session.getKwh());
        assertEquals(endedAt, session.getEndedAt());
    }

    @Test
    void close_ShouldThrow_WhenAlreadyClosed() {
        Session session = new Session();
        session.setStatus(SessionStatus.CLOSED);
        assertThrows(DomainValidationException.class, () -> domain.close(session, BigDecimal.TEN, null, OffsetDateTime.now()));
    }

    @Test
    void close_ShouldThrow_WhenKwhNegative() {
        Session session = new Session();
        session.setStatus(SessionStatus.OPEN);
        assertThrows(DomainValidationException.class, () -> domain.close(session, new BigDecimal("-1"), null, OffsetDateTime.now()));
    }
}
