package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.ConnectorDTO;
import org.example.dto.ConnectorStatusUpdateDTO;
import org.example.service.interfaces.IConnectorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/connectors")
@RequiredArgsConstructor
@Slf4j
public class ConnectorController {

    private final IConnectorService connectorService;

    @PatchMapping("/{id}/status")
    public ResponseEntity<ConnectorDTO> updateConnectorStatus(
            @PathVariable Long id,
            @RequestBody ConnectorStatusUpdateDTO statusUpdateDTO) {
        log.info("Controller: PATCH /connectors/{}/status - Updating status to {}", id, statusUpdateDTO.status());
        ConnectorDTO updatedConnector = connectorService.updateConnectorStatus(id, statusUpdateDTO);
        return ResponseEntity.ok(updatedConnector);
    }

    @PutMapping(value = "/{id}/maintenance-lock", headers = "X-Api-Version=2")
    public ResponseEntity<ConnectorDTO> lockForMaintenance(@PathVariable Long id) {
        log.info("Controller: PUT /connectors/{}/maintenance-lock - Locking connector for maintenance", id);
        ConnectorDTO updatedConnector = connectorService.lockForMaintenance(id);
        return ResponseEntity.ok(updatedConnector);
    }
}