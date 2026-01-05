package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.domain.ConnectorDomain;
import org.example.dto.ConnectorCreateDTO;
import org.example.dto.ConnectorDTO;
import org.example.dto.ConnectorStatusUpdateDTO;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationAuditEntity;
import org.example.entity.StationEntity;
import org.example.mapper.ConnectorMapper;
import org.example.repository.ConnectorRepository;
import org.example.repository.StationAuditRepository;
import org.example.repository.StationRepository;
import org.example.service.interfaces.IConnectorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConnectorService implements IConnectorService {

    private final ConnectorRepository connectorRepository;
    private final StationRepository stationRepository;
    private final StationAuditRepository stationAuditRepository;
    private final ConnectorMapper connectorMapper;
    private final ConnectorDomain connectorDomain;

    @Override
    @Transactional
    public ConnectorDTO addConnectorToStation(Long stationId, ConnectorCreateDTO createDTO) {
        StationEntity station = stationRepository.findById(stationId)
                .orElseThrow(() -> new EntityNotFoundException("Station not found with id: " + stationId));

        ConnectorEntity connector = connectorDomain.create(createDTO, station);
        ConnectorEntity savedConnector = connectorRepository.save(connector);
        return connectorMapper.toDTO(savedConnector);
    }

    @Override
    @Transactional
    public ConnectorDTO updateConnectorStatus(Long connectorId, ConnectorStatusUpdateDTO statusUpdateDTO) {
        ConnectorEntity connector = findConnectorById(connectorId);

        StationAuditEntity audit = connectorDomain.updateStatus(connector, statusUpdateDTO.status());

        if (audit != null) {
            stationAuditRepository.save(audit);
        }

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