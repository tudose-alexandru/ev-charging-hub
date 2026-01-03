package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.SessionDomain;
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
    private final SessionDomain sessionDomain;

    @Override
    public Session openSession(Session session) {
        sessionDomain.open(session, OffsetDateTime.now(clock));
        return repository.save(session);
    }

    @Override
    public Session closeSession(Long sessionId, BigDecimal kwh, OffsetDateTime endedAt) {
        Session session = repository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));
        
        sessionDomain.close(session, kwh, endedAt, OffsetDateTime.now(clock));

        return repository.save(session);
    }
}
