package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.*;
import org.example.service.interfaces.IConnectorService;
import org.example.service.interfaces.IStationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StationController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class StationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IStationService stationService;

    @MockBean
    private IConnectorService connectorService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listStations_ShouldReturnStations() throws Exception {
        StationDTO dto = StationDTO.builder().id(1L).name("Station 1").build();
        when(stationService.listStations()).thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/stations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Station 1"));
    }

    @Test
    void getStation_ShouldReturnStation() throws Exception {
        Long id = 1L;
        StationDTO dto = StationDTO.builder().id(id).name("Station 1").build();
        when(stationService.getStationById(id)).thenReturn(dto);

        mockMvc.perform(get("/stations/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Station 1"));
    }

    @Test
    void createStation_ShouldReturnCreatedStation() throws Exception {
        StationCreateDTO createDTO = new StationCreateDTO("New Station", 45.0, 25.0, "Loc");
        StationDTO responseDTO = StationDTO.builder().id(1L).name("New Station").build();
        when(stationService.createStation(any(StationCreateDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/stations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Station"));
    }

    @Test
    void getStationAvailability_ShouldReturnAvailability() throws Exception {
        Long id = 1L;
        StationAvailabilityDTO dto = StationAvailabilityDTO.builder().id(id).name("Station 1").build();
        when(stationService.getStationAvailability(id)).thenReturn(dto);

        mockMvc.perform(get("/stations/{id}/availability", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Station 1"));
    }

    @Test
    void getStationUtilizationMetrics_WithCorrectVersion_ShouldReturnMetrics() throws Exception {
        Long id = 1L;
        UtilizationMetricsDTO metricsDTO = UtilizationMetricsDTO.builder()
                .stationId(id)
                .totalSessionHours(10.5)
                .build();

        when(stationService.getUtilizationMetrics(id)).thenReturn(metricsDTO);

        mockMvc.perform(get("/stations/{id}/utilization-metrics", id)
                        .header("X-Api-Version", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId").value(id))
                .andExpect(jsonPath("$.totalSessionHours").value(10.5));
    }

    @Test
    void getStationUtilizationMetrics_WithoutVersion_ShouldReturnNotFound() throws Exception {
        Long id = 1L;
        mockMvc.perform(get("/stations/{id}/utilization-metrics", id))
                .andExpect(status().isNotFound());
    }
}
