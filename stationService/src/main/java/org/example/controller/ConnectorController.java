package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.ConnectorDTO;
import org.example.dto.ConnectorStatusUpdateDTO;
import org.example.service.interfaces.IConnectorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/connectors")
@RequiredArgsConstructor
public class ConnectorController {

    private final IConnectorService connectorService;

    @PatchMapping("/{id}/status")
    public ResponseEntity<ConnectorDTO> updateConnectorStatus(
            @PathVariable Long id,
            @RequestBody ConnectorStatusUpdateDTO statusUpdateDTO) {

        ConnectorDTO updatedConnector = connectorService.updateConnectorStatus(id, statusUpdateDTO);
        return ResponseEntity.ok(updatedConnector);
    }
}