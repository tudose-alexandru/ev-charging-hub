package org.example.controller;

import org.example.client.StationClient;
import org.example.dto.ConnectorDTO;
import org.example.repository.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnalyticsController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
public class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StationClient stationClient;

    @MockBean
    private InvoiceRepository invoiceRepository;

    @Test
    void getStationRevenue_WithCorrectVersion_ShouldReturnOk() throws Exception {
        Long stationId = 1L;
        List<ConnectorDTO> connectors = List.of(ConnectorDTO.builder().id(101L).build());
        
        when(stationClient.getStationConnectors(stationId)).thenReturn(connectors);
        when(invoiceRepository.sumRevenueByConnectorIds(org.mockito.ArgumentMatchers.any(Long[].class))).thenReturn(new BigDecimal("150.00"));

        mockMvc.perform(get("/analytics/stations/{stationId}/revenue", stationId)
                        .header("X-Api-Version", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId").value(stationId))
                .andExpect(jsonPath("$.totalRevenue").value(150.00))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    void getStationRevenue_WithoutVersion_ShouldReturnNotFound() throws Exception {
        Long stationId = 1L;
        mockMvc.perform(get("/analytics/stations/{stationId}/revenue", stationId))
                .andExpect(status().isNotFound());
    }
}
