package org.example.service.interfaces;

import org.example.entity.Session;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface ISessionService {
    Session openSession(Session session);
    Session closeSession(Long sessionId, BigDecimal kwh, OffsetDateTime endedAt);
}
