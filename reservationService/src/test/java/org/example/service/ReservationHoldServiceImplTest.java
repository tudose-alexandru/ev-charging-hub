package org.example.service;

import org.example.domain.ReservationHoldDomain;
import org.example.dto.CreateReservationHoldDTO;
import org.example.dto.ReservationHoldDTO;
import org.example.entity.ReservationEntity;
import org.example.entity.ReservationHoldEntity;
import org.example.mapper.ReservationHoldMapper;
import org.example.repository.ReservationHoldRepository;
import org.example.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationHoldServiceImplTest {

    @Mock private ReservationHoldRepository reservationHoldRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private ReservationHoldMapper reservationHoldMapper;
    @Mock private ReservationHoldDomain reservationHoldDomain;

    @InjectMocks private ReservationHoldServiceImpl service;

    @Test // 28
    void createHold_Success() {
        CreateReservationHoldDTO dto = new CreateReservationHoldDTO(1L, 10L, OffsetDateTime.now(), OffsetDateTime.now().plusMinutes(15), OffsetDateTime.now().plusMinutes(15));

        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservationHoldRepository.findActiveOverlappingHolds(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservationHoldDomain.create(any(), any(), any(), any())).thenReturn(new ReservationHoldEntity());
        when(reservationHoldRepository.save(any())).thenReturn(new ReservationHoldEntity());
        when(reservationHoldMapper.toDTO(any())).thenReturn(new ReservationHoldDTO());

        assertDoesNotThrow(() -> service.createHold(dto));
    }

    @Test // 29
    void createHold_Throws_WhenReservationExists() {
        CreateReservationHoldDTO dto = new CreateReservationHoldDTO(1L, 10L, OffsetDateTime.now(), OffsetDateTime.now().plusMinutes(15), OffsetDateTime.now().plusMinutes(15));

        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(List.of(new ReservationEntity()));

        assertThrows(RuntimeException.class, () -> service.createHold(dto));
    }

    @Test // 30
    void createHold_Throws_WhenAnotherHoldExists() {
        CreateReservationHoldDTO dto = new CreateReservationHoldDTO(1L, 10L, OffsetDateTime.now(), OffsetDateTime.now().plusMinutes(15), OffsetDateTime.now().plusMinutes(15));

        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservationHoldRepository.findActiveOverlappingHolds(any(), any(), any(), any())).thenReturn(List.of(new ReservationHoldEntity()));

        assertThrows(RuntimeException.class, () -> service.createHold(dto));
    }

    @Test // 31
    void releaseHold_DeletesIfFound() {
        when(reservationHoldRepository.existsById(1L)).thenReturn(true);
        service.releaseHold(1L);
        verify(reservationHoldRepository).deleteById(1L);
    }

    @Test // 32
    void releaseHold_DoNothingIfNotFound() {
        when(reservationHoldRepository.existsById(1L)).thenReturn(false);
        service.releaseHold(1L);
        verify(reservationHoldRepository, never()).deleteById(1L);
    }
    
    @Test // 33
    void cleanupExpiredHolds_CallsDelete() {
        service.cleanupExpiredHolds();
        verify(reservationHoldRepository).deleteByExpiresAtBefore(any());
    }
}