package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import org.example.domain.ConnectorDomain;
import org.example.dto.ConnectorCreateDTO;
import org.example.dto.ConnectorDTO;
import org.example.dto.ConnectorStatusUpdateDTO;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationAuditEntity;
import org.example.entity.StationEntity;
import org.example.entity.enums.ConnectorStatus;
import org.example.mapper.ConnectorMapper;
import org.example.repository.ConnectorRepository;
import org.example.repository.StationAuditRepository;
import org.example.repository.StationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectorServiceTest {

    @Mock
    private ConnectorRepository connectorRepository;

    @Mock
    private StationRepository stationRepository;

    @Mock
    private StationAuditRepository stationAuditRepository;

    @Mock
    private ConnectorMapper connectorMapper;

    @Mock
    private ConnectorDomain connectorDomain;

    @InjectMocks
    private ConnectorService connectorService;

    private StationEntity stationEntity;
    private ConnectorEntity connectorEntity;
    private ConnectorDTO connectorDTO;
    private ConnectorCreateDTO createDTO;

    @BeforeEach
    void setUp() {
        stationEntity = new StationEntity();
        stationEntity.setId(1L);

        connectorEntity = new ConnectorEntity();
        connectorEntity.setId(1L);
        connectorEntity.setStation(stationEntity);
        connectorEntity.setType("TYPE_2");
        connectorEntity.setStatus(ConnectorStatus.OFFLINE);

        connectorDTO = ConnectorDTO.builder()
                .id(1L)
                .stationId(1L)
                .type("TYPE_2")
                .status(ConnectorStatus.OFFLINE)
                .lastUpdated(OffsetDateTime.now())
                .build();

        createDTO = ConnectorCreateDTO.builder()
                .type("TYPE_2")
                .build();
    }

    @Test
    void addConnectorToStation_ShouldCreateConnector_WhenStationExists() {
        when(stationRepository.findById(1L)).thenReturn(Optional.of(stationEntity));
        when(connectorDomain.create(createDTO, stationEntity)).thenReturn(connectorEntity);
        when(connectorRepository.save(connectorEntity)).thenReturn(connectorEntity);
        when(connectorMapper.toDTO(connectorEntity)).thenReturn(connectorDTO);

        ConnectorDTO result = connectorService.addConnectorToStation(1L, createDTO);

        assertThat(result).isEqualTo(connectorDTO);
        verify(stationRepository).findById(1L);
        verify(connectorDomain).create(createDTO, stationEntity);
        verify(connectorRepository).save(connectorEntity);
    }

    @Test
    void addConnectorToStation_ShouldThrowException_WhenStationNotFound() {
        when(stationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> connectorService.addConnectorToStation(1L, createDTO))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Station not found with id: 1");

        verify(connectorDomain, never()).create(any(), any());
        verify(connectorRepository, never()).save(any());
    }

    @Test
    void addConnectorToStation_ShouldInvokeDomainBeforeRepository() {
        when(stationRepository.findById(1L)).thenReturn(Optional.of(stationEntity));
        when(connectorDomain.create(createDTO, stationEntity)).thenReturn(connectorEntity);
        when(connectorRepository.save(connectorEntity)).thenReturn(connectorEntity);
        when(connectorMapper.toDTO(connectorEntity)).thenReturn(connectorDTO);

        connectorService.addConnectorToStation(1L, createDTO);

        var inOrder = inOrder(connectorDomain, connectorRepository);
        inOrder.verify(connectorDomain).create(createDTO, stationEntity);
        inOrder.verify(connectorRepository).save(connectorEntity);
    }

    @Test
    void updateConnectorStatus_ShouldUpdateAndCreateAudit_WhenStatusChanged() {
        ConnectorStatusUpdateDTO statusUpdate = ConnectorStatusUpdateDTO.builder()
                .status(ConnectorStatus.AVAILABLE)
                .build();

        StationAuditEntity audit = StationAuditEntity.builder()
                .connectorId(1L)
                .stationId(1L)
                .oldStatus("OFFLINE")
                .newStatus("AVAILABLE")
                .changedAt(OffsetDateTime.now())
                .build();

        when(connectorRepository.findById(1L)).thenReturn(Optional.of(connectorEntity));
        when(connectorDomain.updateStatus(connectorEntity, ConnectorStatus.AVAILABLE)).thenReturn(audit);
        when(connectorRepository.save(connectorEntity)).thenReturn(connectorEntity);
        when(connectorMapper.toDTO(connectorEntity)).thenReturn(connectorDTO);

        ConnectorDTO result = connectorService.updateConnectorStatus(1L, statusUpdate);

        assertThat(result).isEqualTo(connectorDTO);
        verify(connectorDomain).updateStatus(connectorEntity, ConnectorStatus.AVAILABLE);
        verify(stationAuditRepository).save(audit);
        verify(connectorRepository).save(connectorEntity);
    }

    @Test
    void updateConnectorStatus_ShouldNotCreateAudit_WhenStatusUnchanged() {
        ConnectorStatusUpdateDTO statusUpdate = ConnectorStatusUpdateDTO.builder()
                .status(ConnectorStatus.OFFLINE)
                .build();

        when(connectorRepository.findById(1L)).thenReturn(Optional.of(connectorEntity));
        when(connectorDomain.updateStatus(connectorEntity, ConnectorStatus.OFFLINE)).thenReturn(null);
        when(connectorRepository.save(connectorEntity)).thenReturn(connectorEntity);
        when(connectorMapper.toDTO(connectorEntity)).thenReturn(connectorDTO);

        ConnectorDTO result = connectorService.updateConnectorStatus(1L, statusUpdate);

        assertThat(result).isEqualTo(connectorDTO);
        verify(stationAuditRepository, never()).save(any());
        verify(connectorRepository).save(connectorEntity);
    }

    @Test
    void updateConnectorStatus_ShouldThrowException_WhenConnectorNotFound() {
        ConnectorStatusUpdateDTO statusUpdate = ConnectorStatusUpdateDTO.builder()
                .status(ConnectorStatus.AVAILABLE)
                .build();

        when(connectorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> connectorService.updateConnectorStatus(1L, statusUpdate))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Connector not found with id: 1");

        verify(connectorDomain, never()).updateStatus(any(), any());
        verify(stationAuditRepository, never()).save(any());
    }

    @Test
    void updateConnectorStatus_ShouldSaveAuditBeforeConnector_WhenStatusChanged() {
        ConnectorStatusUpdateDTO statusUpdate = ConnectorStatusUpdateDTO.builder()
                .status(ConnectorStatus.IN_USE)
                .build();

        StationAuditEntity audit = StationAuditEntity.builder()
                .connectorId(1L)
                .stationId(1L)
                .oldStatus("OFFLINE")
                .newStatus("CHARGING")
                .changedAt(OffsetDateTime.now())
                .build();

        when(connectorRepository.findById(1L)).thenReturn(Optional.of(connectorEntity));
        when(connectorDomain.updateStatus(connectorEntity, ConnectorStatus.IN_USE)).thenReturn(audit);
        when(connectorRepository.save(connectorEntity)).thenReturn(connectorEntity);
        when(connectorMapper.toDTO(connectorEntity)).thenReturn(connectorDTO);

        connectorService.updateConnectorStatus(1L, statusUpdate);

        var inOrder = inOrder(stationAuditRepository, connectorRepository);
        inOrder.verify(stationAuditRepository).save(audit);
        inOrder.verify(connectorRepository).save(connectorEntity);
    }

    @Test
    void getConnectorsByStation_ShouldReturnConnectors_WhenStationExists() {
        List<ConnectorEntity> entities = Arrays.asList(connectorEntity);
        when(stationRepository.existsById(1L)).thenReturn(true);
        when(connectorRepository.findByStationId(1L)).thenReturn(entities);
        when(connectorMapper.toDTO(connectorEntity)).thenReturn(connectorDTO);

        List<ConnectorDTO> result = connectorService.getConnectorsByStation(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(connectorDTO);
        verify(stationRepository).existsById(1L);
        verify(connectorRepository).findByStationId(1L);
    }

    @Test
    void getConnectorsByStation_ShouldReturnEmptyList_WhenNoConnectors() {
        when(stationRepository.existsById(1L)).thenReturn(true);
        when(connectorRepository.findByStationId(1L)).thenReturn(Collections.emptyList());

        List<ConnectorDTO> result = connectorService.getConnectorsByStation(1L);

        assertThat(result).isEmpty();
        verify(connectorRepository).findByStationId(1L);
    }

    @Test
    void getConnectorsByStation_ShouldThrowException_WhenStationNotFound() {
        when(stationRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> connectorService.getConnectorsByStation(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Station not found with id: 1");

        verify(connectorRepository, never()).findByStationId(any());
    }
}
