package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.ReservationAuditDTO;
import org.example.entity.ReservationAuditEntity;
import org.example.mapper.ReservationAuditMapper;
import org.example.repository.ReservationAuditRepository;
import org.example.service.interfaces.ReservationAuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationAuditServiceImpl implements ReservationAuditService {

    private final ReservationAuditRepository reservationAuditRepository;
    private final ReservationAuditMapper reservationAuditMapper;

    @Override
    @Transactional
    public void createAudit(Long reservationId, String oldStatus, String newStatus) {
        ReservationAuditEntity entity = reservationAuditMapper.toEntity(reservationId, oldStatus, newStatus);
        entity.setChangedAt(OffsetDateTime.now());

        reservationAuditRepository.save(entity);
    }

    @Override
    public List<ReservationAuditDTO> getAuditHistory(Long reservationId) {
        List<ReservationAuditEntity> entities = reservationAuditRepository
                .findByReservationIdOrderByChangedAtDesc(reservationId);

        return entities.stream()
                .map(reservationAuditMapper::toDTO)
                .collect(Collectors.toList());
    }
}