package org.example.domain;

import org.example.entity.ReservationEntity;
import org.example.entity.enums.ReservationStatus;
import org.example.exception.DomainValidationException;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReservationDomainTest {

    private final ReservationDomain domain = new ReservationDomain();

    @Test // 1
    void create_ShouldReturnEntity_WhenInputIsValid() {
        OffsetDateTime start = OffsetDateTime.now().plusHours(1);
        OffsetDateTime end = start.plusHours(2);
        
        ReservationEntity result = domain.create(1L, 100L, start, end);
        
        assertNotNull(result);
        assertEquals(ReservationStatus.PENDING, result.getStatus());
        assertEquals(1L, result.getUserId());
        assertEquals(100L, result.getConnectorId());
    }

    @Test // 2
    void create_ShouldThrowException_WhenStartIsAfterEnd() {
        OffsetDateTime start = OffsetDateTime.now().plusHours(2);
        OffsetDateTime end = OffsetDateTime.now().plusHours(1);
        
        assertThrows(DomainValidationException.class, () -> 
            domain.create(1L, 100L, start, end)
        );
    }

    @Test // 3
    void create_ShouldThrowException_WhenDatesAreNull() {
        assertThrows(DomainValidationException.class, () -> 
            domain.create(1L, 100L, null, null)
        );
    }

    @Test // 4
    void cancel_ShouldSetStatusToCancelled_WhenPending() {
        ReservationEntity entity = new ReservationEntity();
        entity.setStatus(ReservationStatus.PENDING);
        
        domain.cancel(entity);
        
        assertEquals(ReservationStatus.CANCELLED, entity.getStatus());
        assertNotNull(entity.getUpdatedAt());
    }

    @Test // 5
    void cancel_ShouldSetStatusToCancelled_WhenConfirmed() {
        ReservationEntity entity = new ReservationEntity();
        entity.setStatus(ReservationStatus.CONFIRMED);
        
        domain.cancel(entity);
        
        assertEquals(ReservationStatus.CANCELLED, entity.getStatus());
    }

    @Test // 6
    void cancel_ShouldThrowException_WhenAlreadyCancelled() {
        ReservationEntity entity = new ReservationEntity();
        entity.setStatus(ReservationStatus.CANCELLED);
        
        assertThrows(DomainValidationException.class, () -> 
            domain.cancel(entity)
        );
    }

    @Test // 7
    void validateTimeslot_ShouldPass_WhenIntervalIsValid() {
        OffsetDateTime start = OffsetDateTime.now().plusHours(1);
        OffsetDateTime end = start.plusHours(1);
        assertDoesNotThrow(() -> domain.validateTimeslot(start, end));
    }

    @Test // 8
    void validateTimeslot_ShouldThrow_WhenStartAfterEnd() {
        OffsetDateTime start = OffsetDateTime.now().plusHours(2);
        OffsetDateTime end = start.minusHours(1);
        assertThrows(DomainValidationException.class, () -> domain.validateTimeslot(start, end));
    }

    @Test // 9
    void validateTimeslot_ShouldThrow_WhenStartIsNull() {
        assertThrows(DomainValidationException.class, () -> domain.validateTimeslot(null, OffsetDateTime.now()));
    }

    @Test // 10
    void create_ShouldSetTimestamps() {
        ReservationEntity result = domain.create(1L, 1L, OffsetDateTime.now().plusHours(1), OffsetDateTime.now().plusHours(2));
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }
}