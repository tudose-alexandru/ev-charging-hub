package org.example.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.ReservationDomain;
import org.example.dto.CreateReservationDTO;
import org.example.dto.ReservationDTO;
import org.example.dto.SearchReservationsDTO;
import org.example.dto.ValidateTimeslotDTO;
import org.example.entity.ReservationEntity;
import org.example.entity.ReservationHoldEntity;
import org.example.entity.enums.ReservationStatus;
import org.example.mapper.ReservationMapper;
import org.example.repository.ReservationHoldRepository;
import org.example.repository.ReservationRepository;
import org.example.service.interfaces.ReservationAuditService;
import org.example.service.interfaces.ReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link ReservationService}.
 * Orchestrates reservation creation, cancellation, and searches.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationHoldRepository reservationHoldRepository; // Injectat nou pentru validare
    private final ReservationMapper reservationMapper;
    private final ReservationAuditService reservationAuditService;
    private final ReservationDomain reservationDomain; // Injectat nou

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ReservationDTO createReservation(CreateReservationDTO createDTO) {
        log.info("Service: Creating reservation for User: {} on Connector: {}",
                createDTO.getUserId(), createDTO.getConnectorId());

        // 1. Validare disponibilitate (check-then-act)
        ValidateTimeslotDTO validateDTO = new ValidateTimeslotDTO();
        validateDTO.setConnectorId(createDTO.getConnectorId());
        validateDTO.setStartTs(createDTO.getStartTs());
        validateDTO.setEndTs(createDTO.getEndTs());

        if (!validateTimeslot(validateDTO)) {
            log.warn("Service: Creation failed. Timeslot occupied for Connector: {}", createDTO.getConnectorId());
            throw new RuntimeException("Selected timeslot is not available");
            // Sau un custom exception: TimeslotOccupiedException
        }

        // 2. Creare entitate prin Domain
        ReservationEntity entity = reservationDomain.create(
                createDTO.getUserId(),
                createDTO.getConnectorId(),
                createDTO.getStartTs(),
                createDTO.getEndTs()
        );

        // 3. Salvare
        ReservationEntity savedEntity = reservationRepository.save(entity);
        log.info("Service: Reservation persisted with ID: {}", savedEntity.getId());

        // Emit event here (e.g., Kafka, RabbitMQ)
        log.debug("Service: Event emitted for reservation ID: {}", savedEntity.getId());

        return reservationMapper.toDTO(savedEntity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void cancelReservation(Long id) {
        log.info("Service: Request to cancel reservation ID: {}", id);

        ReservationEntity entity = reservationRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Service: Reservation not found ID: {}", id);
                    return new RuntimeException("Reservation not found with id: " + id);
                });

        String oldStatus = entity.getStatus().name();

        // Delegate logic to Domain
        reservationDomain.cancel(entity);

        // Save & Audit
        reservationRepository.save(entity);
        reservationAuditService.createAudit(id, oldStatus, ReservationStatus.CANCELLED.name());

        log.info("Service: Reservation ID: {} successfully cancelled", id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ReservationDTO getReservation(Long id) {
        ReservationEntity entity = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        return reservationMapper.toDTO(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ReservationDTO> searchReservations(SearchReservationsDTO searchDTO) {
        log.debug("Service: Searching reservations with criteria: {}", searchDTO);

        List<ReservationEntity> entities = reservationRepository.searchReservations(
                searchDTO.getUserId(),
                searchDTO.getConnectorId(),
                searchDTO.getStatus(),
                searchDTO.getStartDate(),
                searchDTO.getEndDate()
        );

        return entities.stream()
                .map(reservationMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean validateTimeslot(ValidateTimeslotDTO validateDTO) {
        log.debug("Service: Validating timeslot connector: {}, start: {}, end: {}",
                validateDTO.getConnectorId(), validateDTO.getStartTs(), validateDTO.getEndTs());

        // 1. Verifică suprapuneri cu Rezervări existente
        List<ReservationEntity> overlappingReservations = reservationRepository.findOverlappingReservations(
                validateDTO.getConnectorId(),
                validateDTO.getStartTs(),
                validateDTO.getEndTs()
        );

        if (!overlappingReservations.isEmpty()) {
            log.debug("Service: Timeslot INVALID. Found {} overlapping reservations.", overlappingReservations.size());
            return false;
        }

        // 2. Verifică suprapuneri cu HOLD-uri active (FIX-ul important)
        List<ReservationHoldEntity> overlappingHolds = reservationHoldRepository.findActiveOverlappingHolds(
                validateDTO.getConnectorId(),
                validateDTO.getStartTs(),
                validateDTO.getEndTs(),
                OffsetDateTime.now()
        );

        if (!overlappingHolds.isEmpty()) {
            log.debug("Service: Timeslot INVALID. Found {} active holds.", overlappingHolds.size());
            return false;
        }

        log.debug("Service: Timeslot AVAILABLE.");
        return true;
    }
}