package org.example.mapper;

import org.example.dto.ReservationHoldDTO;
import org.example.entity.ReservationHoldEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationHoldMapperTest {

    private ReservationHoldMapper mapper;
    private ReservationHoldEntity entity;

    @BeforeEach
    void setUp() {
        mapper = new ReservationHoldMapper();
        entity = ReservationHoldEntity.builder()
                .id(1L)
                .userId(100L)
                .connectorId(200L)
                .startTs(OffsetDateTime.now())
                .endTs(OffsetDateTime.now().plusHours(1))
                .expiresAt(OffsetDateTime.now().plusMinutes(15))
                .build();
    }

    @Test
    void toDTO_ShouldMapAllFields() {
        ReservationHoldDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(entity.getId());
        assertThat(dto.getUserId()).isEqualTo(entity.getUserId());
        assertThat(dto.getConnectorId()).isEqualTo(entity.getConnectorId());
        assertThat(dto.getStartTs()).isEqualTo(entity.getStartTs());
        assertThat(dto.getEndTs()).isEqualTo(entity.getEndTs());
        assertThat(dto.getExpiresAt()).isEqualTo(entity.getExpiresAt());
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
