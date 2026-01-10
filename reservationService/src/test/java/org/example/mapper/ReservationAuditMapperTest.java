package org.example.mapper;

import org.example.dto.ReservationAuditDTO;
import org.example.entity.ReservationAuditEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationAuditMapperTest {

    private ReservationAuditMapper mapper;
    private ReservationAuditEntity entity;

    @BeforeEach
    void setUp() {
        mapper = new ReservationAuditMapper();
        entity = ReservationAuditEntity.builder()
                .id(1L)
                .reservationId(10L)
                .oldStatus("PENDING")
                .newStatus("CONFIRMED")
                .changedAt(OffsetDateTime.now())
                .build();
    }

    @Test
    void toDTO_ShouldMapAllFields() {
        ReservationAuditDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(entity.getId());
        assertThat(dto.getReservationId()).isEqualTo(entity.getReservationId());
        assertThat(dto.getOldStatus()).isEqualTo(entity.getOldStatus());
        assertThat(dto.getNewStatus()).isEqualTo(entity.getNewStatus());
        assertThat(dto.getChangedAt()).isEqualTo(entity.getChangedAt());
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
