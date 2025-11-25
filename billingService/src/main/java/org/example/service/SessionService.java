package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Session;
import org.example.entity.enums.SessionStatus;
import org.example.repository.SessionRepository;
import org.example.service.interfaces.ISessionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class SessionService implements ISessionService {

    private final SessionRepository repository;
    private final Clock clock;

    @Override
    public Session openSession(Session session) {
        session.setStatus(SessionStatus.OPEN);
        if (session.getStartedAt() == null) {
            session.setStartedAt(OffsetDateTime.now(clock));
        }
        session.setCreatedAt(OffsetDateTime.now(clock));
        return repository.save(session);
    }

    @Override
    public Session closeSession(Long sessionId, BigDecimal kwh, OffsetDateTime endedAt) {
        Session session = repository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));
        if (session.getStatus() == SessionStatus.CLOSED) {
            throw new IllegalArgumentException("Session is already CLOSED and cannot be closed again");
        }
        session.setStatus(SessionStatus.CLOSED);
        session.setKwh(kwh);
        session.setEndedAt(endedAt != null ? endedAt : OffsetDateTime.now(clock));

        return repository.save(session);
    }
}
