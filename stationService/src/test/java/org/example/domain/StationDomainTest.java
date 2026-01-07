package org.example.domain;

import org.example.dto.StationCreateDTO;
import org.example.dto.StationUpdateDTO;
import org.example.entity.StationEntity;
import org.example.mapper.StationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StationDomainTest {

    @Mock
    private StationMapper stationMapper;

    @InjectMocks
    private StationDomain stationDomain;

    private StationCreateDTO createDTO;
    private StationEntity stationEntity;
    private StationUpdateDTO updateDTO;

    @BeforeEach
    void setUp() {
        createDTO = StationCreateDTO.builder()
                .name("Test Station")
                .latitude(45.5)
                .longitude(25.5)
                .location("Test Location")
                .build();
        
        stationEntity = new StationEntity();
        stationEntity.setId(1L);
        stationEntity.setName("Test Station");
        stationEntity.setLatitude(45.5);
        stationEntity.setLongitude(25.5);
        stationEntity.setLocation("Test Location");

        updateDTO = StationUpdateDTO.builder()
                .name("Updated Station")
                .latitude(46.0)
                .longitude(26.0)
                .location("Updated Location")
                .build();
    }

    @Test
    void create_ShouldMapDTOToEntity() {
        when(stationMapper.toEntity(createDTO)).thenReturn(stationEntity);

        StationEntity result = stationDomain.create(createDTO);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(stationEntity);
        verify(stationMapper).toEntity(createDTO);
    }

    @Test
    void create_ShouldInvokeMapperOnce() {
        when(stationMapper.toEntity(createDTO)).thenReturn(stationEntity);

        stationDomain.create(createDTO);

        verify(stationMapper, times(1)).toEntity(createDTO);
    }

    @Test
    void update_ShouldUpdateAllFields_WhenAllFieldsProvided() {
        stationDomain.update(stationEntity, updateDTO);

        assertThat(stationEntity.getName()).isEqualTo("Updated Station");
        assertThat(stationEntity.getLatitude()).isEqualTo(46.0);
        assertThat(stationEntity.getLongitude()).isEqualTo(26.0);
        assertThat(stationEntity.getLocation()).isEqualTo("Updated Location");
    }

    @Test
    void update_ShouldUpdateOnlyName() {
        StationUpdateDTO partialUpdate = StationUpdateDTO.builder()
                .name("New Name")
                .build();

        stationDomain.update(stationEntity, partialUpdate);

        assertThat(stationEntity.getName()).isEqualTo("New Name");
        assertThat(stationEntity.getLatitude()).isEqualTo(45.5);
        assertThat(stationEntity.getLongitude()).isEqualTo(25.5);
        assertThat(stationEntity.getLocation()).isEqualTo("Test Location");
    }

    @Test
    void update_ShouldUpdateOnlyCoordinates() {
        StationUpdateDTO coordinatesUpdate = StationUpdateDTO.builder()
                .latitude(50.0)
                .longitude(30.0)
                .build();

        stationDomain.update(stationEntity, coordinatesUpdate);

        assertThat(stationEntity.getName()).isEqualTo("Test Station");
        assertThat(stationEntity.getLatitude()).isEqualTo(50.0);
        assertThat(stationEntity.getLongitude()).isEqualTo(30.0);
        assertThat(stationEntity.getLocation()).isEqualTo("Test Location");
    }

    @Test
    void update_ShouldUpdateOnlyLocation() {
        StationUpdateDTO locationUpdate = StationUpdateDTO.builder()
                .location("New Location")
                .build();

        stationDomain.update(stationEntity, locationUpdate);

        assertThat(stationEntity.getName()).isEqualTo("Test Station");
        assertThat(stationEntity.getLocation()).isEqualTo("New Location");
    }

    @Test
    void update_ShouldNotUpdateFields_WhenAllFieldsNull() {
        StationUpdateDTO nullUpdate = StationUpdateDTO.builder().build();
        String originalName = stationEntity.getName();
        Double originalLat = stationEntity.getLatitude();
        Double originalLng = stationEntity.getLongitude();
        String originalLocation = stationEntity.getLocation();

        stationDomain.update(stationEntity, nullUpdate);

        assertThat(stationEntity.getName()).isEqualTo(originalName);
        assertThat(stationEntity.getLatitude()).isEqualTo(originalLat);
        assertThat(stationEntity.getLongitude()).isEqualTo(originalLng);
        assertThat(stationEntity.getLocation()).isEqualTo(originalLocation);
    }
}
