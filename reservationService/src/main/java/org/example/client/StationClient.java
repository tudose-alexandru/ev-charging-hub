package org.example.client;

import org.example.dto.ConnectorDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "station-service")
public interface StationClient {

    @GetMapping("/connectors/{id}")
    ConnectorDTO getConnectorById(@PathVariable("id") Long id);
}
