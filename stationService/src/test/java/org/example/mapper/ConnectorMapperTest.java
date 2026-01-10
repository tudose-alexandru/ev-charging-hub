package org.example.mapper;

import org.example.dto.ConnectorAvailabilityDTO;
import org.example.dto.ConnectorDTO;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationEntity;
import org.example.entity.enums.ConnectorStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectorMapperTest {

    private ConnectorMapper mapper;
    private ConnectorEntity entity;

    @BeforeEach
    void setUp() {
        mapper = new ConnectorMapper();
        entity = new ConnectorEntity();
        entity.setId(1L);
        entity.setType("CCS");
        entity.setStatus(ConnectorStatus.AVAILABLE);
        entity.setLastUpdated(OffsetDateTime.now());

        StationEntity station = new StationEntity();
        station.setId(10L);
        entity.setStation(station);
    }

    @Test
    void toDTO_ShouldMapAllFields() {
        ConnectorDTO dto = mapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.stationId()).isEqualTo(10L);
        assertThat(dto.type()).isEqualTo(entity.getType());
        assertThat(dto.status()).isEqualTo(entity.getStatus());
        assertThat(dto.lastUpdated()).isEqualTo(entity.getLastUpdated());
    }

    @Test
    void toAvailabilityDTO_ShouldMapEssentialFields() {
        ConnectorAvailabilityDTO dto = mapper.toAvailabilityDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.type()).isEqualTo(entity.getType());
        assertThat(dto.status()).isEqualTo(entity.getStatus());
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(mapper.toDTO(null)).isNull();
    }
}
