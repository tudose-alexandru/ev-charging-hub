package org.example.mapper;

import org.example.dto.ReservationDTO;
import org.example.entity.ReservationEntity;
import org.example.entity.enums.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationMapperTest {

    private ReservationMapper mapper;
    private ReservationEntity entity;

    @BeforeEach
    void setUp() {
        mapper = new ReservationMapper();
        entity = ReservationEntity.builder()
                .id(1L)
                .userId(100L)
                .connectorId(200L)
                .startTs(OffsetDateTime.now())
                .endTs(OffsetDateTime.now().plusHours(1))
                .status(ReservationStatus.CONFIRMED)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }

    @Test
    void toDTO_ShouldMapAllFields() {
        ReservationDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(entity.getId());
        assertThat(dto.getUserId()).isEqualTo(entity.getUserId());
        assertThat(dto.getConnectorId()).isEqualTo(entity.getConnectorId());
        assertThat(dto.getStartTs()).isEqualTo(entity.getStartTs());
        assertThat(dto.getEndTs()).isEqualTo(entity.getEndTs());
        assertThat(dto.getStatus()).isEqualTo(entity.getStatus());
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
