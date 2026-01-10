package org.example.service;

import org.example.domain.SessionDomain;
import org.example.entity.Session;
import org.example.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionRepository repository;
    @Mock
    private SessionDomain sessionDomain;
    @Mock
    private Clock clock;
    @Mock
    private org.example.client.ReservationClient reservationClient;

    @InjectMocks
    private SessionService service;

    @BeforeEach
    void setUp() {
        lenient().when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
        lenient().when(clock.instant()).thenReturn(Instant.parse("2026-01-03T12:00:00Z"));
    }

    @Test
    void initializeFromReservation_ShouldFetchReservationAndOpenSession() {
        Long reservationId = 123L;
        org.example.dto.ReservationDTO reservationDTO = org.example.dto.ReservationDTO.builder()
                .id(reservationId)
                .connectorId(456L)
                .build();
        
        when(reservationClient.getReservationById(reservationId)).thenReturn(reservationDTO);
        when(repository.save(any(Session.class))).thenAnswer(i -> i.getArguments()[0]);

        Session result = service.initializeFromReservation(reservationId);

        assertNotNull(result);
        assertEquals(reservationId, result.getReservationId());
        assertEquals(456L, result.getConnectorId());
        verify(reservationClient).getReservationById(reservationId);
        verify(repository).save(any(Session.class));
    }

    @Test
    void openSession_ShouldCallDomainAndSave() {
        Session session = new Session();
        when(repository.save(session)).thenReturn(session);
        
        Session result = service.openSession(session);
        
        assertNotNull(result);
        verify(sessionDomain).open(eq(session), any());
        verify(repository).save(session);
    }

    @Test
    void closeSession_ShouldCallDomainAndSave_WhenExists() {
        Session session = new Session();
        session.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(session));
        when(repository.save(session)).thenReturn(session);
        
        OffsetDateTime endedAt = OffsetDateTime.now();
        Session result = service.closeSession(1L, BigDecimal.TEN, endedAt);
        
        assertNotNull(result);
        verify(sessionDomain).close(eq(session), eq(BigDecimal.TEN), eq(endedAt), any());
        verify(repository).save(session);
    }

    @Test
    void closeSession_ShouldThrow_WhenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.closeSession(1L, BigDecimal.TEN, null));
    }
}
