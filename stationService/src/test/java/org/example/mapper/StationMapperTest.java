package org.example.mapper;

import org.example.dto.StationAvailabilityDTO;
import org.example.dto.StationDTO;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationEntity;
import org.example.entity.enums.ConnectorStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StationMapperTest {

    @Mock
    private ConnectorMapper connectorMapper;

    @InjectMocks
    private StationMapper stationMapper;

    private StationEntity entity;

    @BeforeEach
    void setUp() {
        entity = new StationEntity();
        entity.setId(1L);
        entity.setName("Central Station");
        entity.setLatitude(44.4);
        entity.setLongitude(26.1);
        entity.setLocation("Bucharest");
    }

    @Test
    void toDTO_ShouldMapBasicFields() {
        StationDTO dto = stationMapper.toDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.name()).isEqualTo(entity.getName());
        assertThat(dto.latitude()).isEqualTo(entity.getLatitude());
        assertThat(dto.longitude()).isEqualTo(entity.getLongitude());
        assertThat(dto.location()).isEqualTo(entity.getLocation());
    }

    @Test
    void toDTO_ShouldMapConnectors() {
        entity.setConnectors(Collections.singletonList(new ConnectorEntity()));
        
        stationMapper.toDTO(entity);

        verify(connectorMapper).toDTO(any(ConnectorEntity.class));
    }

    @Test
    void toAvailabilityDTO_ShouldMapFields() {
        entity.setConnectors(Collections.singletonList(new ConnectorEntity()));

        StationAvailabilityDTO dto = stationMapper.toAvailabilityDTO(entity);

        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.name()).isEqualTo(entity.getName());
        verify(connectorMapper).toAvailabilityDTO(any(ConnectorEntity.class));
    }

    @Test
    void toDTO_ShouldReturnNull_WhenEntityIsNull() {
        assertThat(stationMapper.toDTO(null)).isNull();
    }
}
