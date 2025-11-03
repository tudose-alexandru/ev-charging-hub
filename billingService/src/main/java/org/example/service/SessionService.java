package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Session;
import org.example.entity.enums.SessionStatus;
import org.example.repository.SessionRepository;
import org.example.service.interfaces.ISessionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class SessionService implements ISessionService {

    private final SessionRepository repository;

    @Override
    public Session openSession(Session session) {
        session.setStatus(SessionStatus.OPEN);
        session.setCreatedAt(OffsetDateTime.now());
        return repository.save(session);
    }

    @Override
    public Session closeSession(Long sessionId, BigDecimal kwh, OffsetDateTime endedAt) {
        Session session = repository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + sessionId));

        session.setStatus(SessionStatus.CLOSED);
        session.setKwh(kwh);
        session.setEndedAt(endedAt != null ? endedAt : OffsetDateTime.now());

        return repository.save(session);
    }
}
