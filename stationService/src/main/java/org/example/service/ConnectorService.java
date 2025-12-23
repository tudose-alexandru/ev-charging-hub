package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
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
import org.example.service.interfaces.IConnectorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConnectorService implements IConnectorService {

    private final ConnectorRepository connectorRepository;
    private final StationRepository stationRepository;
    private final StationAuditRepository stationAuditRepository;
    private final ConnectorMapper connectorMapper;

    @Override
    @Transactional
    public ConnectorDTO addConnectorToStation(Long stationId, ConnectorCreateDTO createDTO) {
        StationEntity station = stationRepository.findById(stationId)
                .orElseThrow(() -> new EntityNotFoundException("Station not found with id: " + stationId));

        ConnectorEntity connector = connectorMapper.toEntity(createDTO);
        connector.setStation(station);
        connector.setStatus(ConnectorStatus.OFFLINE);
        connector.setLastUpdated(OffsetDateTime.now());

        ConnectorEntity savedConnector = connectorRepository.save(connector);
        return connectorMapper.toDTO(savedConnector);
    }

    @Override
    @Transactional
    public ConnectorDTO updateConnectorStatus(Long connectorId, ConnectorStatusUpdateDTO statusUpdateDTO) {
        ConnectorEntity connector = findConnectorById(connectorId);
        ConnectorStatus newStatus = statusUpdateDTO.status();
        ConnectorStatus oldStatus = connector.getStatus();

        if (newStatus == oldStatus) {
            return connectorMapper.toDTO(connector);
        }

        StationAuditEntity audit = StationAuditEntity.builder()
                .connectorId(connectorId)
                .stationId(connector.getStation().getId())
                .oldStatus(oldStatus.name())
                .newStatus(newStatus.name())
                .changedAt(OffsetDateTime.now())
                .build();

        stationAuditRepository.save(audit);

        connector.setStatus(newStatus);
        connector.setLastUpdated(OffsetDateTime.now());

        ConnectorEntity updatedConnector = connectorRepository.save(connector);
        return connectorMapper.toDTO(updatedConnector);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConnectorDTO> getConnectorsByStation(Long stationId) {
        if (!stationRepository.existsById(stationId)) {
            throw new EntityNotFoundException("Station not found with id: " + stationId);
        }

        return connectorRepository.findByStationId(stationId).stream()
                .map(connectorMapper::toDTO)
                .collect(Collectors.toList());
    }

    private ConnectorEntity findConnectorById(Long id) {
        return connectorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Connector not found with id: " + id));
    }
}