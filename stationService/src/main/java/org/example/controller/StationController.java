package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class StationController {

    private final IStationService stationService;
    private final IConnectorService connectorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StationDTO createStation(@RequestBody StationCreateDTO createDTO) {
        log.info("Controller: POST /stations - Creating station: {}", createDTO.name());
        StationDTO result = stationService.createStation(createDTO);
        log.info("Controller: Station created with id: {}", result.id());
        return result;
    }

    @PatchMapping("/{id}")
    public ResponseEntity<StationDTO> updateStation(
            @PathVariable Long id,
            @RequestBody StationUpdateDTO updateDTO) {
        log.info("Controller: PATCH /stations/{} - Updating station", id);
        StationDTO updatedStation = stationService.updateStation(id, updateDTO);
        return ResponseEntity.ok(updatedStation);
    }

    @GetMapping
    public ResponseEntity<List<StationDTO>> listStations() {
        log.info("Controller: GET /stations - Listing all stations");
        return ResponseEntity.ok(stationService.listStations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StationDTO> getStation(@PathVariable Long id) {
        log.info("Controller: GET /stations/{} - Getting station by id", id);
        return ResponseEntity.ok(stationService.getStationById(id));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<StationAvailabilityDTO> getStationAvailability(@PathVariable Long id) {
        log.info("Controller: GET /stations/{}/availability - Getting station availability", id);
        return ResponseEntity.ok(stationService.getStationAvailability(id));
    }

    @PostMapping("/{id}/connectors")
    @ResponseStatus(HttpStatus.CREATED)
    public ConnectorDTO addConnectorToStation(
            @PathVariable("id") Long stationId,
            @RequestBody ConnectorCreateDTO createDTO) {
        log.info("Controller: POST /stations/{}/connectors - Adding connector to station", stationId);
        ConnectorDTO result = connectorService.addConnectorToStation(stationId, createDTO);
        log.info("Controller: Connector created with id: {}", result.id());
        return result;
    }

    @GetMapping("/{id}/connectors")
    public ResponseEntity<List<ConnectorDTO>> getStationConnectors(@PathVariable("id") Long stationId) {
        log.info("Controller: GET /stations/{}/connectors - Getting connectors for station", stationId);
        return ResponseEntity.ok(connectorService.getConnectorsByStation(stationId));
    }

    @GetMapping(value = "/{id}/utilization-metrics", headers = "X-Api-Version=2")
    public ResponseEntity<UtilizationMetricsDTO> getStationUtilizationMetrics(@PathVariable Long id) {
        log.info("Controller: GET /stations/{}/utilization-metrics - Getting utilization metrics", id);
        return ResponseEntity.ok(stationService.getUtilizationMetrics(id));
    }
}