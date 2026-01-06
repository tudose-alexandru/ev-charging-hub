package org.example.domain;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.ConnectorCreateDTO;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationAuditEntity;
import org.example.entity.StationEntity;
import org.example.entity.enums.ConnectorStatus;
import org.example.mapper.ConnectorMapper;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConnectorDomain {

    private final ConnectorMapper connectorMapper;

    public ConnectorEntity create(ConnectorCreateDTO createDTO, StationEntity station) {
        log.debug("Domain: Creating connector for station: {}", station.getId());
        ConnectorEntity connector = connectorMapper.toEntity(createDTO);
        connector.setStation(station);
        connector.setStatus(ConnectorStatus.OFFLINE);
        connector.setLastUpdated(OffsetDateTime.now());
        return connector;
    }

    public StationAuditEntity updateStatus(ConnectorEntity connector, ConnectorStatus newStatus) {
        ConnectorStatus oldStatus = connector.getStatus();

        if (newStatus == oldStatus) {
            log.debug("Domain: Status unchanged for connector: {}", connector.getId());
            return null;
        }

        log.debug("Domain: Updating connector {} status from {} to {}",
                connector.getId(), oldStatus, newStatus);

        connector.setStatus(newStatus);
        connector.setLastUpdated(OffsetDateTime.now());

        return StationAuditEntity.builder()
                .connectorId(connector.getId())
                .stationId(connector.getStation().getId())
                .oldStatus(oldStatus.name())
                .newStatus(newStatus.name())
                .changedAt(OffsetDateTime.now())
                .build();
    }
}
