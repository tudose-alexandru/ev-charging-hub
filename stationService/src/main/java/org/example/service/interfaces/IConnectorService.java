package org.example.service.interfaces;

import org.example.dto.ConnectorCreateDTO;
import org.example.dto.ConnectorDTO;
import org.example.dto.ConnectorStatusUpdateDTO;

import java.util.List;

/**
 * Service interface for connector management.
 * Handles operations related to charging connectors, including addition to stations and status updates.
 *
 * @author Alexandru Tudose
 * @version 1.0
 */
public interface IConnectorService {

    /**
     * Adds a new connector to an existing charging station.
     *
     * @param stationId the unique identifier of the station
     * @param createDTO the data transfer object containing connector details
     * @return the created connector DTO
     * @throws jakarta.persistence.EntityNotFoundException if the station is not found
     */
    ConnectorDTO addConnectorToStation(Long stationId, ConnectorCreateDTO createDTO);

    /**
     * Updates the operational status of a specific connector and creates an audit record.
     *
     * @param connectorId the unique identifier of the connector
     * @param statusUpdateDTO the data transfer object containing the new status
     * @return the updated connector DTO
     * @throws jakarta.persistence.EntityNotFoundException if the connector is not found
     */
    ConnectorDTO updateConnectorStatus(Long connectorId, ConnectorStatusUpdateDTO statusUpdateDTO);

    /**
     * Retrieves all connectors associated with a specific charging station.
     *
     * @param stationId the unique identifier of the station
     * @return a list of connector DTOs
     * @throws jakarta.persistence.EntityNotFoundException if the station is not found
     */
    List<ConnectorDTO> getConnectorsByStation(Long stationId);

    /**
     * Locks a connector for maintenance if there are no active or upcoming reservations.
     *
     * @param connectorId the unique identifier of the connector
     * @return the updated connector DTO
     * @throws IllegalStateException if there are pending reservations
     * @throws jakarta.persistence.EntityNotFoundException if the connector is not found
     */
    ConnectorDTO lockForMaintenance(Long connectorId);
}