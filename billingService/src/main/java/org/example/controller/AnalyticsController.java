package org.example.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.client.StationClient;
import org.example.dto.ConnectorDTO;
import org.example.dto.StationRevenueDTO;
import org.example.repository.InvoiceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
@Slf4j
public class AnalyticsController {

    private final StationClient stationClient;
    private final InvoiceRepository invoiceRepository;

    @GetMapping(value = "/stations/{stationId}/revenue", headers = "X-Api-Version=2")
    public ResponseEntity<StationRevenueDTO> getStationRevenue(@PathVariable Long stationId) {
        log.info("REST request to get revenue for station ID: {}", stationId);
        
        List<ConnectorDTO> connectors = stationClient.getStationConnectors(stationId);
        List<Long> connectorIds = connectors.stream()
                .map(ConnectorDTO::id)
                .collect(Collectors.toList());

        BigDecimal totalRevenue = BigDecimal.ZERO;
        if (!connectorIds.isEmpty()) {
            totalRevenue = invoiceRepository.sumRevenueByConnectorIds(connectorIds.toArray(new Long[0]));
            if (totalRevenue == null) {
                totalRevenue = BigDecimal.ZERO;
            }
        }

        return ResponseEntity.ok(StationRevenueDTO.builder()
                .stationId(stationId)
                .totalRevenue(totalRevenue)
                .currency("EUR")
                .build());
    }
}
