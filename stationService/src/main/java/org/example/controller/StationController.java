package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.*;
import org.example.service.interfaces.IConnectorService;
import org.example.service.interfaces.IStationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stations")
@RequiredArgsConstructor
public class StationController {

    private final IStationService stationService;
    private final IConnectorService connectorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StationDTO createStation(@RequestBody StationCreateDTO createDTO) {
        return stationService.createStation(createDTO);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<StationDTO> updateStation(
            @PathVariable Long id,
            @RequestBody StationUpdateDTO updateDTO) {
        StationDTO updatedStation = stationService.updateStation(id, updateDTO);
        return ResponseEntity.ok(updatedStation);
    }

    @GetMapping
    public ResponseEntity<List<StationDTO>> listStations() {
        return ResponseEntity.ok(stationService.listStations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StationDTO> getStation(@PathVariable Long id) {
        return ResponseEntity.ok(stationService.getStationById(id));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<StationAvailabilityDTO> getStationAvailability(@PathVariable Long id) {
        return ResponseEntity.ok(stationService.getStationAvailability(id));
    }

    @PostMapping("/{id}/connectors")
    @ResponseStatus(HttpStatus.CREATED)
    public ConnectorDTO addConnectorToStation(
            @PathVariable("id") Long stationId,
            @RequestBody ConnectorCreateDTO createDTO) {
        return connectorService.addConnectorToStation(stationId, createDTO);
    }

    @GetMapping("/{id}/connectors")
    public ResponseEntity<List<ConnectorDTO>> getStationConnectors(@PathVariable("id") Long stationId) {
        return ResponseEntity.ok(connectorService.getConnectorsByStation(stationId));
    }
}