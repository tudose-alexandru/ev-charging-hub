package org.example.service;

import org.example.domain.ReservationAuditDomain;
import org.example.dto.ReservationAuditDTO;
import org.example.entity.ReservationAuditEntity;
import org.example.mapper.ReservationAuditMapper;
import org.example.repository.ReservationAuditRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationAuditServiceImplTest {

    @Mock private ReservationAuditRepository reservationAuditRepository;
    @Mock private ReservationAuditMapper reservationAuditMapper;
    @Mock private ReservationAuditDomain reservationAuditDomain;

    @InjectMocks private ReservationAuditServiceImpl service;

    @Test // 34
    void createAudit_SavesEntity() {
        when(reservationAuditDomain.create(any(), any(), any())).thenReturn(new ReservationAuditEntity());
        
        service.createAudit(1L, "PENDING", "CONFIRMED");
        
        verify(reservationAuditRepository).save(any());
    }

    @Test // 35
    void getAuditHistory_ReturnsList() {
        when(reservationAuditRepository.findByReservationIdOrderByChangedAtDesc(1L))
                .thenReturn(List.of(new ReservationAuditEntity()));
        when(reservationAuditMapper.toDTO(any())).thenReturn(new ReservationAuditDTO());

        service.getAuditHistory(1L);
        
        verify(reservationAuditMapper).toDTO(any());
    }
}