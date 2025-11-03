package org.example.service.interfaces;

import org.example.dto.ConnectorCreateDTO;
import org.example.dto.ConnectorDTO;
import org.example.dto.ConnectorStatusUpdateDTO;

import java.util.List;

public interface IConnectorService {

    /**
     * Corespunde cu: POST /stations/{id}/connectors
     */
    ConnectorDTO addConnectorToStation(Long stationId, ConnectorCreateDTO createDTO);

    /**
     * Corespunde cu: PATCH /connectors/{id}/status
     * (Această metodă ar trebui să se ocupe și de crearea StationAuditEntity)
     */
    ConnectorDTO updateConnectorStatus(Long connectorId, ConnectorStatusUpdateDTO statusUpdateDTO);

    /**
     * Corespunde cu: GET /stations/{id}/connectors
     */
    List<ConnectorDTO> getConnectorsByStation(Long stationId);
}