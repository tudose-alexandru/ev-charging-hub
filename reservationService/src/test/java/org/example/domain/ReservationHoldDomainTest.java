package org.example.domain;

import org.example.entity.ReservationHoldEntity;
import org.example.exception.DomainValidationException;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationHoldDomainTest {

    private final ReservationHoldDomain domain = new ReservationHoldDomain();

    @Test // 11
    void create_ShouldSetExpirationTime() {
        OffsetDateTime start = OffsetDateTime.now().plusHours(1);
        OffsetDateTime end = start.plusMinutes(30);
        
        ReservationHoldEntity result = domain.create(1L, 10L, start, end);
        
        assertNotNull(result.getExpiresAt());
        assertTrue(result.getExpiresAt().isAfter(OffsetDateTime.now()));
    }

    @Test // 12
    void create_ShouldThrowException_WhenIntervalInvalid() {
        OffsetDateTime start = OffsetDateTime.now().plusHours(2);
        OffsetDateTime end = start.minusHours(1);
        
        assertThrows(DomainValidationException.class, () -> 
            domain.create(1L, 10L, start, end)
        );
    }

    @Test // 13
    void create_ShouldMapFieldsCorrectly() {
        Long userId = 5L;
        Long connId = 2L;
        ReservationHoldEntity result = domain.create(userId, connId, OffsetDateTime.now().plusHours(1), OffsetDateTime.now().plusHours(2));
        
        assertEquals(userId, result.getUserId());
        assertEquals(connId, result.getConnectorId());
    }

    @Test // 14
    void validateTimeslot_ShouldThrow_WhenEndIsNull() {
        assertThrows(DomainValidationException.class, () -> 
            domain.create(1L, 1L, OffsetDateTime.now(), null)
        );
    }
    
    @Test // 15
    void create_ShouldAllowValidFutureDate() {
        assertDoesNotThrow(() -> 
            domain.create(1L, 1L, OffsetDateTime.now().plusDays(1), OffsetDateTime.now().plusDays(1).plusHours(1))
        );
    }
}