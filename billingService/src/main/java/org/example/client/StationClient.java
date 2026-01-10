package org.example.client;

import org.example.dto.ConnectorDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "station-service")
public interface StationClient {

    @GetMapping("/stations/{id}/connectors")
    List<ConnectorDTO> getStationConnectors(@PathVariable("id") Long stationId);
}
