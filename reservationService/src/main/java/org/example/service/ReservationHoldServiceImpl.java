package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.CreateReservationHoldDTO;
import org.example.dto.ReservationHoldDTO;
import org.example.entity.ReservationHoldEntity;
import org.example.mapper.ReservationHoldMapper;
import org.example.repository.ReservationHoldRepository;
import org.example.service.interfaces.ReservationHoldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationHoldServiceImpl implements ReservationHoldService {

    private final ReservationHoldRepository reservationHoldRepository;
    private final ReservationHoldMapper reservationHoldMapper;

    @Override
    @Transactional
    public ReservationHoldDTO createHold(CreateReservationHoldDTO createDTO) {
        ReservationHoldEntity entity = reservationHoldMapper.toEntity(createDTO);

        ReservationHoldEntity savedEntity = reservationHoldRepository.save(entity);

        return reservationHoldMapper.toDTO(savedEntity);
    }

    @Override
    @Transactional
    public void releaseHold(Long id) {
        reservationHoldRepository.deleteById(id);
    }

    @Override
    public ReservationHoldDTO getHold(Long id) {
        ReservationHoldEntity entity = reservationHoldRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation hold not found with id: " + id));

        return reservationHoldMapper.toDTO(entity);
    }

    @Override
    public List<ReservationHoldDTO> getHoldsByUser(Long userId) {
        List<ReservationHoldEntity> entities = reservationHoldRepository.findByUserId(userId);

        return entities.stream()
                .map(reservationHoldMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cleanupExpiredHolds() {
        OffsetDateTime now = OffsetDateTime.now();
        reservationHoldRepository.deleteByExpiresAtBefore(now);
    }
}