package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.ReservationHoldDomain;
import org.example.dto.CreateReservationHoldDTO;
import org.example.dto.ReservationHoldDTO;
import org.example.entity.ReservationHoldEntity;
import org.example.mapper.ReservationHoldMapper;
import org.example.repository.ReservationHoldRepository;
import org.example.repository.ReservationRepository;
import org.example.service.interfaces.ReservationHoldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ReservationHoldService}.
 * Manages the lifecycle of reservation holds, including creation, release, and cleanup.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationHoldServiceImpl implements ReservationHoldService {

    private final ReservationHoldRepository reservationHoldRepository;
    private final ReservationRepository reservationRepository; // Pentru check overlap cu rezervari
    private final ReservationHoldMapper reservationHoldMapper;
    private final ReservationHoldDomain reservationHoldDomain; // Injectam Domain-ul

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ReservationHoldDTO createHold(CreateReservationHoldDTO createDTO) {
        log.info("Service: Request to create hold for User: {} on Connector: {}", createDTO.getUserId(), createDTO.getConnectorId());

        // 1. Validare Cross-Entity (Responsabilitate Service sau Domain complex)
        // Verificam daca exista deja rezervari CONFIRMED/PENDING
        var overlappingReservations = reservationRepository.findOverlappingReservations(
                createDTO.getConnectorId(), createDTO.getStartTs(), createDTO.getEndTs());

        if (!overlappingReservations.isEmpty()) {
            log.warn("Service: Create hold failed. Connector {} is already reserved.", createDTO.getConnectorId());
            throw new RuntimeException("Connector is not available for hold");
        }

        // Verificam daca exista alte Hold-uri active
        var overlappingHolds = reservationHoldRepository.findActiveOverlappingHolds(
                createDTO.getConnectorId(), createDTO.getStartTs(), createDTO.getEndTs(), OffsetDateTime.now());

        if (!overlappingHolds.isEmpty()) {
            log.warn("Service: Create hold failed. Connector {} has active holds.", createDTO.getConnectorId());
            throw new RuntimeException("Connector is currently held by another user");
        }

        // 2. Delegare catre Domain pentru constructie si validare interna
        ReservationHoldEntity entity = reservationHoldDomain.create(
                createDTO.getUserId(),
                createDTO.getConnectorId(),
                createDTO.getStartTs(),
                createDTO.getEndTs()
        );

        ReservationHoldEntity savedEntity = reservationHoldRepository.save(entity);
        log.info("Service: Hold created successfully with ID: {}", savedEntity.getId());

        return reservationHoldMapper.toDTO(savedEntity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void releaseHold(Long id) {
        log.info("Service: Releasing hold ID: {}", id);
        if (reservationHoldRepository.existsById(id)) {
            reservationHoldRepository.deleteById(id);
            log.debug("Service: Hold ID: {} deleted", id);
        } else {
            log.warn("Service: Hold ID: {} not found for release", id);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ReservationHoldDTO getHold(Long id) {
        return reservationHoldRepository.findById(id)
                .map(reservationHoldMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Reservation hold not found with id: " + id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ReservationHoldDTO> getHoldsByUser(Long userId) {
        return reservationHoldRepository.findByUserId(userId).stream()
                .map(reservationHoldMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void cleanupExpiredHolds() {
        log.debug("Service: Running cleanup for expired holds");
        OffsetDateTime now = OffsetDateTime.now();
        // Aici ar fi ideal sa folosim o metoda custom care returneaza ce a sters pentru log, dar deleteBy e ok
        reservationHoldRepository.deleteByExpiresAtBefore(now);
    }
}