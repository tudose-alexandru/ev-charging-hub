package org.example.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.client.ReservationClient;
import org.example.domain.ConnectorDomain;
import org.example.dto.*;
import org.example.entity.ConnectorEntity;
import org.example.entity.StationAuditEntity;
import org.example.entity.StationEntity;
import org.example.entity.enums.ConnectorStatus;
import org.example.entity.enums.ReservationStatus;
import org.example.mapper.ConnectorMapper;
import org.example.repository.ConnectorRepository;
import org.example.repository.StationAuditRepository;
import org.example.repository.StationRepository;
import org.example.service.interfaces.IConnectorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link IConnectorService}.
 * Manages the connectors and their status within a charging station.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ConnectorService implements IConnectorService {

    private final ConnectorRepository connectorRepository;
    private final StationRepository stationRepository;
    private final StationAuditRepository stationAuditRepository;
    private final ConnectorMapper connectorMapper;
    private final ConnectorDomain connectorDomain;
    private final ReservationClient reservationClient;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ConnectorDTO addConnectorToStation(Long stationId, ConnectorCreateDTO createDTO) {
        log.info("Service: Adding connector to station: {}", stationId);
        StationEntity station = stationRepository.findById(stationId)
                .orElseThrow(() -> new EntityNotFoundException("Station not found with id: " + stationId));

        ConnectorEntity connector = connectorDomain.create(createDTO, station);
        ConnectorEntity savedConnector = connectorRepository.save(connector);
        log.info("Service: Connector created with id: {}", savedConnector.getId());
        return connectorMapper.toDTO(savedConnector);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ConnectorDTO updateConnectorStatus(Long connectorId, ConnectorStatusUpdateDTO statusUpdateDTO) {
        log.info("Service: Updating status for connector: {} to {}", connectorId, statusUpdateDTO.status());
        ConnectorEntity connector = findConnectorById(connectorId);

        StationAuditEntity audit = connectorDomain.updateStatus(connector, statusUpdateDTO.status());

        if (audit != null) {
            stationAuditRepository.save(audit);
            log.info("Service: Audit record created for connector: {}", connectorId);
        }

        ConnectorEntity updatedConnector = connectorRepository.save(connector);
        log.info("Service: Connector {} status updated successfully", connectorId);
        return connectorMapper.toDTO(updatedConnector);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ConnectorDTO lockForMaintenance(Long connectorId) {
        log.info("Service: Attempting to lock connector {} for maintenance", connectorId);
        
        List<ReservationDTO> activeReservations;
        try {
            activeReservations = reservationClient.searchReservations(connectorId, ReservationStatus.CONFIRMED);
        } catch (Exception e) {
            log.error("Failed to check reservations for connector {}: {}", connectorId, e.getMessage());
            throw new IllegalStateException("Could not verify connector status with reservation service. Please try again later.");
        }
        
        if (!activeReservations.isEmpty()) {
            log.warn("Service: Cannot lock connector {} for maintenance. Found {} active/upcoming reservations", 
                    connectorId, activeReservations.size());
            throw new IllegalStateException("Connector has active or upcoming reservations");
        }

        return updateConnectorStatus(connectorId, new ConnectorStatusUpdateDTO(ConnectorStatus.OFFLINE));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<ConnectorDTO> getConnectorsByStation(Long stationId) {
        log.info("Service: Getting connectors for station: {}", stationId);
        if (!stationRepository.existsById(stationId)) {
            throw new EntityNotFoundException("Station not found with id: " + stationId);
        }

        List<ConnectorDTO> connectors = connectorRepository.findByStationId(stationId).stream()
                .map(connectorMapper::toDTO)
                .collect(Collectors.toList());
        log.debug("Service: Found {} connectors for station: {}", connectors.size(), stationId);
        return connectors;
    }

    private ConnectorEntity findConnectorById(Long id) {
        return connectorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Connector not found with id: " + id));
    }
}