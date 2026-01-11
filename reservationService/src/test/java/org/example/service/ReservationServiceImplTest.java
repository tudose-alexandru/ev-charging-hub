package org.example.service;

import org.example.client.BillingClient;
import org.example.client.StationClient;
import org.example.domain.ReservationDomain;
import org.example.dto.*;
import org.example.entity.ReservationEntity;
import org.example.entity.ReservationHoldEntity;
import org.example.entity.enums.ConnectorStatus;
import org.example.entity.enums.InvoiceStatus;
import org.example.entity.enums.ReservationStatus;
import org.example.mapper.ReservationMapper;
import org.example.repository.ReservationHoldRepository;
import org.example.repository.ReservationRepository;
import org.example.service.interfaces.ReservationAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private ReservationHoldRepository reservationHoldRepository;
    @Mock private ReservationMapper reservationMapper;
    @Mock private ReservationAuditService reservationAuditService;
    @Mock private ReservationDomain reservationDomain;
    @Mock private StationClient stationClient;
    @Mock private BillingClient billingClient;

    @InjectMocks private ReservationServiceImpl service;

    @Test // 16
    void createReservation_Success() {
        CreateReservationDTO dto = new CreateReservationDTO(1L, 10L, OffsetDateTime.now(), OffsetDateTime.now().plusHours(1));
        ReservationEntity entity = new ReservationEntity();
        entity.setId(100L);

        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservationHoldRepository.findActiveOverlappingHolds(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservationDomain.create(any(), any(), any(), any())).thenReturn(entity);
        when(reservationRepository.save(any())).thenReturn(entity);
        when(reservationMapper.toDTO(any())).thenReturn(new ReservationDTO());

        assertDoesNotThrow(() -> service.createReservation(dto));
        verify(reservationRepository).save(entity);
    }

    @Test // 17
    void createReservation_Throws_WhenReservationOverlaps() {
        CreateReservationDTO dto = new CreateReservationDTO(1L, 10L, OffsetDateTime.now(), OffsetDateTime.now().plusHours(1));
        
        when(reservationRepository.findOverlappingReservations(any(), any(), any()))
                .thenReturn(List.of(new ReservationEntity()));

        assertThrows(RuntimeException.class, () -> service.createReservation(dto));
        verify(reservationRepository, never()).save(any());
    }

    @Test // 18
    void createReservation_Throws_WhenHoldOverlaps() {
        CreateReservationDTO dto = new CreateReservationDTO(1L, 10L, OffsetDateTime.now(), OffsetDateTime.now().plusHours(1));
        
        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(Collections.emptyList());
        // Aici simulăm că există un Hold activ!
        when(reservationHoldRepository.findActiveOverlappingHolds(any(), any(), any(), any()))
                .thenReturn(List.of(new ReservationHoldEntity()));

        assertThrows(RuntimeException.class, () -> service.createReservation(dto));
        verify(reservationRepository, never()).save(any());
    }

    @Test // 19
    void cancelReservation_Success() {
        Long resId = 1L;
        ReservationEntity entity = new ReservationEntity();
        entity.setId(resId);
        entity.setStatus(ReservationStatus.PENDING);

        when(reservationRepository.findById(resId)).thenReturn(Optional.of(entity));
        
        service.cancelReservation(resId);

        verify(reservationDomain).cancel(entity);
        verify(reservationRepository).save(entity);
        verify(reservationAuditService).createAudit(eq(resId), eq("PENDING"), eq("CANCELLED"));
    }

    @Test // 20
    void cancelReservation_Throws_NotFound() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.cancelReservation(99L));
    }

    @Test // 21
    void getReservation_Success() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(new ReservationEntity()));
        when(reservationMapper.toDTO(any())).thenReturn(new ReservationDTO());
        
        assertNotNull(service.getReservation(1L));
    }

    @Test // 22
    void getReservation_NotFound() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.getReservation(1L));
    }

    @Test // 23
    void validateTimeslot_ReturnsTrue_WhenAvailable() {
        ValidateTimeslotDTO dto = new ValidateTimeslotDTO();
        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservationHoldRepository.findActiveOverlappingHolds(any(), any(), any(), any())).thenReturn(Collections.emptyList());

        assertTrue(service.validateTimeslot(dto));
    }

    @Test // 24
    void validateTimeslot_ReturnsFalse_WhenReservationExists() {
        ValidateTimeslotDTO dto = new ValidateTimeslotDTO();
        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(List.of(new ReservationEntity()));
        
        assertFalse(service.validateTimeslot(dto));
    }

    @Test // 25
    void validateTimeslot_ReturnsFalse_WhenHoldExists() {
        ValidateTimeslotDTO dto = new ValidateTimeslotDTO();
        when(reservationRepository.findOverlappingReservations(any(), any(), any())).thenReturn(Collections.emptyList());
        when(reservationHoldRepository.findActiveOverlappingHolds(any(), any(), any(), any())).thenReturn(List.of(new ReservationHoldEntity()));
        
        assertFalse(service.validateTimeslot(dto));
    }
    
    @Test // 26
    void searchReservations_CallsRepo() {
        service.searchReservations(org.example.dto.SearchReservationsDTO.builder().build());
        verify(reservationRepository).searchReservations(any(), any(), any(), any(), any());
    }

    @Test // 27
    void createReservation_MapsResultToDTO() {
        // Setup minimal pentru succes
        CreateReservationDTO dto = new CreateReservationDTO(1L, 1L, OffsetDateTime.now(), OffsetDateTime.now().plusHours(1));
        ReservationEntity entity = new ReservationEntity();
        when(reservationDomain.create(any(), any(), any(), any())).thenReturn(entity);
        when(reservationRepository.save(any())).thenReturn(entity);
        
        service.createReservation(dto);
        verify(reservationMapper).toDTO(entity);
    }

    @Test
    void checkUserEligibility_ShouldReturnFalse_WhenHasOpenInvoices() {
        InvoiceDTO unpaidInvoice = InvoiceDTO.builder()
                .amount(BigDecimal.TEN)
                .status(InvoiceStatus.OPEN)
                .build();
        when(billingClient.listInvoices()).thenReturn(List.of(unpaidInvoice));

        assertFalse(service.checkUserEligibility(1L));
    }

    @Test
    void checkUserEligibility_ShouldReturnTrue_WhenNoOpenInvoices() {
        InvoiceDTO paidInvoice = InvoiceDTO.builder()
                .amount(BigDecimal.TEN)
                .status(InvoiceStatus.PAID)
                .build();
        when(billingClient.listInvoices()).thenReturn(List.of(paidInvoice));

        assertTrue(service.checkUserEligibility(1L));
    }

    @Test
    void createValidatedBooking_ShouldThrow_WhenConnectorOffline() {
        CreateReservationDTO dto = new CreateReservationDTO(1L, 10L, OffsetDateTime.now(), OffsetDateTime.now().plusHours(1));
        when(billingClient.listInvoices()).thenReturn(Collections.emptyList());
        when(stationClient.getConnectorById(10L)).thenReturn(ConnectorDTO.builder().status(ConnectorStatus.OFFLINE).build());

        assertThrows(IllegalStateException.class, () -> service.createValidatedBooking(dto));
    }
}