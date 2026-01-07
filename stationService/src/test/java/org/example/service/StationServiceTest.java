package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import org.example.domain.StationDomain;
import org.example.dto.StationAvailabilityDTO;
import org.example.dto.StationCreateDTO;
import org.example.dto.StationDTO;
import org.example.dto.StationUpdateDTO;
import org.example.entity.StationEntity;
import org.example.mapper.StationMapper;
import org.example.repository.StationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StationServiceTest {

    @Mock
    private StationRepository stationRepository;

    @Mock
    private StationMapper stationMapper;

    @Mock
    private StationDomain stationDomain;

    @InjectMocks
    private StationService stationService;

    private StationEntity stationEntity;
    private StationDTO stationDTO;
    private StationCreateDTO createDTO;
    private StationUpdateDTO updateDTO;

    @BeforeEach
    void setUp() {
        stationEntity = new StationEntity();
        stationEntity.setId(1L);
        stationEntity.setName("Test Station");

        stationDTO = StationDTO.builder()
                .id(1L)
                .name("Test Station")
                .latitude(45.5)
                .longitude(25.5)
                .location("Test Location")
                .connectors(Collections.emptyList())
                .build();

        createDTO = StationCreateDTO.builder()
                .name("New Station")
                .latitude(45.5)
                .longitude(25.5)
                .location("New Location")
                .build();

        updateDTO = StationUpdateDTO.builder()
                .name("Updated Station")
                .build();
    }

    @Test
    void listStations_ShouldReturnAllStations() {
        List<StationEntity> entities = Arrays.asList(stationEntity);
        when(stationRepository.findAll()).thenReturn(entities);
        when(stationMapper.toDTO(stationEntity)).thenReturn(stationDTO);

        List<StationDTO> result = stationService.listStations();

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(stationDTO);
        verify(stationRepository).findAll();
    }

    @Test
    void listStations_ShouldReturnEmptyList_WhenNoStations() {
        when(stationRepository.findAll()).thenReturn(Collections.emptyList());

        List<StationDTO> result = stationService.listStations();

        assertThat(result).isEmpty();
        verify(stationRepository).findAll();
    }

    @Test
    void getStationById_ShouldReturnStation_WhenExists() {
        when(stationRepository.findById(1L)).thenReturn(Optional.of(stationEntity));
        when(stationMapper.toDTO(stationEntity)).thenReturn(stationDTO);

        StationDTO result = stationService.getStationById(1L);

        assertThat(result).isEqualTo(stationDTO);
        verify(stationRepository).findById(1L);
        verify(stationMapper).toDTO(stationEntity);
    }

    @Test
    void getStationById_ShouldThrowException_WhenNotFound() {
        when(stationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stationService.getStationById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Station not found with id: 1");
        
        verify(stationMapper, never()).toDTO(any());
    }

    @Test
    void createStation_ShouldCreateAndReturnStation() {
        when(stationDomain.create(createDTO)).thenReturn(stationEntity);
        when(stationRepository.save(stationEntity)).thenReturn(stationEntity);
        when(stationMapper.toDTO(stationEntity)).thenReturn(stationDTO);

        StationDTO result = stationService.createStation(createDTO);

        assertThat(result).isEqualTo(stationDTO);
        verify(stationDomain).create(createDTO);
        verify(stationRepository).save(stationEntity);
        verify(stationMapper).toDTO(stationEntity);
    }

    @Test
    void createStation_ShouldInvokeDomainBeforeRepository() {
        when(stationDomain.create(createDTO)).thenReturn(stationEntity);
        when(stationRepository.save(stationEntity)).thenReturn(stationEntity);
        when(stationMapper.toDTO(stationEntity)).thenReturn(stationDTO);

        stationService.createStation(createDTO);

        var inOrder = inOrder(stationDomain, stationRepository);
        inOrder.verify(stationDomain).create(createDTO);
        inOrder.verify(stationRepository).save(stationEntity);
    }

    @Test
    void updateStation_ShouldUpdateAndReturnStation() {
        when(stationRepository.findById(1L)).thenReturn(Optional.of(stationEntity));
        doNothing().when(stationDomain).update(stationEntity, updateDTO);
        when(stationRepository.save(stationEntity)).thenReturn(stationEntity);
        when(stationMapper.toDTO(stationEntity)).thenReturn(stationDTO);

        StationDTO result = stationService.updateStation(1L, updateDTO);

        assertThat(result).isEqualTo(stationDTO);
        verify(stationDomain).update(stationEntity, updateDTO);
        verify(stationRepository).save(stationEntity);
    }

    @Test
    void updateStation_ShouldThrowException_WhenNotFound() {
        when(stationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stationService.updateStation(1L, updateDTO))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Station not found with id: 1");

        verify(stationDomain, never()).update(any(), any());
        verify(stationRepository, never()).save(any());
    }

    @Test
    void getStationAvailability_ShouldReturnAvailability() {
        StationAvailabilityDTO availabilityDTO = StationAvailabilityDTO.builder()
                .id(1L)
                .name("Test Station")
                .connectors(Collections.emptyList())
                .build();

        when(stationRepository.findById(1L)).thenReturn(Optional.of(stationEntity));
        when(stationMapper.toAvailabilityDTO(stationEntity)).thenReturn(availabilityDTO);

        StationAvailabilityDTO result = stationService.getStationAvailability(1L);

        assertThat(result).isEqualTo(availabilityDTO);
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Test Station");
        verify(stationRepository).findById(1L);
    }

    @Test
    void getStationAvailability_ShouldThrowException_WhenStationNotFound() {
        when(stationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stationService.getStationAvailability(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Station not found with id: 1");

        verify(stationMapper, never()).toAvailabilityDTO(any());
    }
}
