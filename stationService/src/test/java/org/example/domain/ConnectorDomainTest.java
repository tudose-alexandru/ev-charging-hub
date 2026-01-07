package org.example.domain;

import org.example.dto.ConnectorCreateDTO;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationAuditEntity;
import org.example.entity.StationEntity;
import org.example.entity.enums.ConnectorStatus;
import org.example.mapper.ConnectorMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectorDomainTest {

    @Mock
    private ConnectorMapper connectorMapper;

    @InjectMocks
    private ConnectorDomain connectorDomain;

    private ConnectorCreateDTO createDTO;
    private ConnectorEntity connectorEntity;
    private StationEntity stationEntity;

    @BeforeEach
    void setUp() {
        createDTO = ConnectorCreateDTO.builder()
                .type("TYPE_2")
                .build();

        stationEntity = new StationEntity();
        stationEntity.setId(1L);
        stationEntity.setName("Test Station");

        connectorEntity = new ConnectorEntity();
        connectorEntity.setId(1L);
        connectorEntity.setType("TYPE_2");
    }

    @Test
    void create_ShouldSetInitialStatusAndStation() {
        when(connectorMapper.toEntity(createDTO)).thenReturn(connectorEntity);

        ConnectorEntity result = connectorDomain.create(createDTO, stationEntity);

        assertThat(result).isNotNull();
        assertThat(result.getStation()).isEqualTo(stationEntity);
        assertThat(result.getStatus()).isEqualTo(ConnectorStatus.OFFLINE);
        assertThat(result.getLastUpdated()).isNotNull();
        verify(connectorMapper).toEntity(createDTO);
    }

    @Test
    void create_ShouldAlwaysSetStatusToOffline() {
        when(connectorMapper.toEntity(createDTO)).thenReturn(connectorEntity);
        connectorEntity.setStatus(ConnectorStatus.IN_USE);

        ConnectorEntity result = connectorDomain.create(createDTO, stationEntity);

        assertThat(result.getStatus()).isEqualTo(ConnectorStatus.OFFLINE);
    }

    @Test
    void create_ShouldInvokeMapperOnce() {
        when(connectorMapper.toEntity(createDTO)).thenReturn(connectorEntity);

        connectorDomain.create(createDTO, stationEntity);

        verify(connectorMapper, times(1)).toEntity(createDTO);
    }

    @Test
    void updateStatus_ShouldReturnNull_WhenStatusUnchanged() {
        connectorEntity.setStatus(ConnectorStatus.AVAILABLE);

        StationAuditEntity audit = connectorDomain.updateStatus(connectorEntity, ConnectorStatus.AVAILABLE);

        assertThat(audit).isNull();
        assertThat(connectorEntity.getStatus()).isEqualTo(ConnectorStatus.AVAILABLE);
    }

    @Test
    void updateStatus_ShouldUpdateStatusAndCreateAudit_WhenStatusChanged() {
        connectorEntity.setStation(stationEntity);
        connectorEntity.setStatus(ConnectorStatus.OFFLINE);

        StationAuditEntity audit = connectorDomain.updateStatus(connectorEntity, ConnectorStatus.AVAILABLE);

        assertThat(audit).isNotNull();
        assertThat(audit.getConnectorId()).isEqualTo(1L);
        assertThat(audit.getStationId()).isEqualTo(1L);
        assertThat(audit.getOldStatus()).isEqualTo("OFFLINE");
        assertThat(audit.getNewStatus()).isEqualTo("AVAILABLE");
        assertThat(audit.getChangedAt()).isNotNull();
        assertThat(connectorEntity.getStatus()).isEqualTo(ConnectorStatus.AVAILABLE);
        assertThat(connectorEntity.getLastUpdated()).isNotNull();
    }

    @Test
    void updateStatus_ShouldHandleTransitionToCharging() {
        connectorEntity.setStation(stationEntity);
        connectorEntity.setStatus(ConnectorStatus.AVAILABLE);

        StationAuditEntity audit = connectorDomain.updateStatus(connectorEntity, ConnectorStatus.IN_USE);

        assertThat(audit.getOldStatus()).isEqualTo("AVAILABLE");
        assertThat(audit.getNewStatus()).isEqualTo("CHARGING");
        assertThat(connectorEntity.getStatus()).isEqualTo(ConnectorStatus.IN_USE);
    }

    @Test
    void updateStatus_ShouldHandleTransitionToFaulted() {
        connectorEntity.setStation(stationEntity);
        connectorEntity.setStatus(ConnectorStatus.IN_USE);

        StationAuditEntity audit = connectorDomain.updateStatus(connectorEntity, ConnectorStatus.FAULTED);

        assertThat(audit.getOldStatus()).isEqualTo("CHARGING");
        assertThat(audit.getNewStatus()).isEqualTo("FAULTED");
        assertThat(connectorEntity.getStatus()).isEqualTo(ConnectorStatus.FAULTED);
    }

    @Test
    void updateStatus_ShouldHandleMultipleConsecutiveTransitions() {
        connectorEntity.setStation(stationEntity);
        connectorEntity.setStatus(ConnectorStatus.OFFLINE);

        StationAuditEntity audit1 = connectorDomain.updateStatus(connectorEntity, ConnectorStatus.AVAILABLE);
        assertThat(audit1).isNotNull();
        
        StationAuditEntity audit2 = connectorDomain.updateStatus(connectorEntity, ConnectorStatus.IN_USE);
        assertThat(audit2).isNotNull();
        
        StationAuditEntity audit3 = connectorDomain.updateStatus(connectorEntity, ConnectorStatus.AVAILABLE);
        assertThat(audit3).isNotNull();

        assertThat(connectorEntity.getStatus()).isEqualTo(ConnectorStatus.AVAILABLE);
    }
}
