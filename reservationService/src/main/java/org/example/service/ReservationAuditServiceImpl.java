package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.ReservationAuditDomain;
import org.example.dto.ReservationAuditDTO;
import org.example.entity.ReservationAuditEntity;
import org.example.mapper.ReservationAuditMapper;
import org.example.repository.ReservationAuditRepository;
import org.example.service.interfaces.ReservationAuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ReservationAuditService}.
 * Handles the persistence and retrieval of reservation audit logs.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationAuditServiceImpl implements ReservationAuditService {

    private final ReservationAuditRepository reservationAuditRepository;
    private final ReservationAuditMapper reservationAuditMapper;
    private final ReservationAuditDomain reservationAuditDomain;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void createAudit(Long reservationId, String oldStatus, String newStatus) {
        // Delegare la domain
        ReservationAuditEntity entity = reservationAuditDomain.create(reservationId, oldStatus, newStatus);

        reservationAuditRepository.save(entity);
        log.info("AUDIT: Reservation ID {} status changed from {} to {}", reservationId, oldStatus, newStatus);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ReservationAuditDTO> getAuditHistory(Long reservationId) {
        log.debug("Service: Fetching audit history for Reservation ID: {}", reservationId);
        return reservationAuditRepository
                .findByReservationIdOrderByChangedAtDesc(reservationId)
                .stream()
                .map(reservationAuditMapper::toDTO)
                .collect(Collectors.toList());
    }
}