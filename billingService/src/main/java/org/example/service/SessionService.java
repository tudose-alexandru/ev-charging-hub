package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.SessionDomain;
import org.example.entity.Session;
import org.example.repository.SessionRepository;
import org.example.service.interfaces.ISessionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Implementation of {@link ISessionService}.
 * Manages the lifecycle of charging sessions by interacting with the repository and domain logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService implements ISessionService {

    private final SessionRepository repository;
    private final Clock clock;
    private final SessionDomain sessionDomain;
    private final org.example.client.ReservationClient reservationClient;

    /**
     * {@inheritDoc}
     */
    @Override
    public Session openSession(Session session) {
        log.info("Opening session for reservation ID: {}", session.getReservationId());
        sessionDomain.open(session, OffsetDateTime.now(clock));
        Session saved = repository.save(session);
        log.info("Session opened with ID: {}", saved.getId());
        return saved;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Session initializeFromReservation(Long reservationId) {
        log.info("Initializing session from reservation ID: {}", reservationId);
        org.example.dto.ReservationDTO reservation;
        try {
            reservation = reservationClient.getReservationById(reservationId);
        } catch (Exception e) {
            log.error("Failed to fetch reservation {} from reservation-service: {}", reservationId, e.getMessage());
            throw new IllegalArgumentException("Reservation not found with id: " + reservationId);
        }
        
        Session session = Session.builder()
                .reservationId(reservation.getId())
                .connectorId(reservation.getConnectorId())
                .build();
        
        return openSession(session);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Session closeSession(Long sessionId, BigDecimal kwh, OffsetDateTime endedAt) {
        log.info("Closing session ID: {} with kWh: {}", sessionId, kwh);
        Session session = repository.findById(sessionId)
                .orElseThrow(() -> {
                    log.error("Session not found with id: {}", sessionId);
                    return new IllegalArgumentException("Session not found with id: " + sessionId);
                });
        
        sessionDomain.close(session, kwh, endedAt, OffsetDateTime.now(clock));

        Session saved = repository.save(session);
        log.info("Session ID: {} closed", sessionId);
        return saved;
    }
}
