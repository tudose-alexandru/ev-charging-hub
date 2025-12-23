package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.CreateReservationDTO;
import org.example.dto.ReservationDTO;
import org.example.dto.SearchReservationsDTO;
import org.example.dto.ValidateTimeslotDTO;
import org.example.entity.ReservationEntity;
import org.example.entity.enums.ReservationStatus;
import org.example.mapper.ReservationMapper;
import org.example.repository.ReservationRepository;
import org.example.service.interfaces.ReservationAuditService;
import org.example.service.interfaces.ReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final ReservationAuditService reservationAuditService;

    @Override
    @Transactional
    public ReservationDTO createReservation(CreateReservationDTO createReservationDTO) {
        ReservationEntity entity = reservationMapper.toEntity(createReservationDTO);
        entity.setStatus(ReservationStatus.PENDING);
        entity.setCreatedAt(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());

        ReservationEntity savedEntity = reservationRepository.save(entity);

        // Emit event here (e.g., Kafka, RabbitMQ)

        return reservationMapper.toDTO(savedEntity);
    }

    @Override
    @Transactional
    public void cancelReservation(Long id) {
        ReservationEntity entity = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        String oldStatus = entity.getStatus().name();
        entity.setStatus(ReservationStatus.CANCELLED);
        entity.setUpdatedAt(OffsetDateTime.now());

        reservationRepository.save(entity);

        // Create audit record
        reservationAuditService.createAudit(id, oldStatus, ReservationStatus.CANCELLED.name());

        // Emit event here (e.g., Kafka, RabbitMQ)
    }

    @Override
    public ReservationDTO getReservation(Long id) {
        ReservationEntity entity = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        return reservationMapper.toDTO(entity);
    }

    @Override
    public List<ReservationDTO> searchReservations(SearchReservationsDTO searchDTO) {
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

    @Override
    public boolean validateTimeslot(ValidateTimeslotDTO validateDTO) {
        List<ReservationEntity> overlapping = reservationRepository.findOverlappingReservations(
                validateDTO.getConnectorId(),
                validateDTO.getStartTs(),
                validateDTO.getEndTs()
        );

        return overlapping.isEmpty();
    }
}