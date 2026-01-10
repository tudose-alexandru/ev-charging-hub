package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.ConnectorDTO;
import org.example.dto.ConnectorStatusUpdateDTO;
import org.example.entity.enums.ConnectorStatus;
import org.example.service.interfaces.IConnectorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConnectorController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class ConnectorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IConnectorService connectorService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void updateConnectorStatus_ShouldReturnUpdatedConnector() throws Exception {
        Long id = 1L;
        ConnectorStatusUpdateDTO updateDTO = new ConnectorStatusUpdateDTO(ConnectorStatus.IN_USE);
        ConnectorDTO responseDTO = ConnectorDTO.builder().id(id).status(ConnectorStatus.IN_USE).build();

        when(connectorService.updateConnectorStatus(eq(id), any(ConnectorStatusUpdateDTO.class))).thenReturn(responseDTO);

        mockMvc.perform(patch("/connectors/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_USE"));
    }

    @Test
    void lockForMaintenance_WithCorrectVersion_ShouldReturnUpdatedConnector() throws Exception {
        Long id = 1L;
        ConnectorDTO responseDTO = ConnectorDTO.builder().id(id).status(ConnectorStatus.OFFLINE).build();

        when(connectorService.lockForMaintenance(id)).thenReturn(responseDTO);

        mockMvc.perform(put("/connectors/{id}/maintenance-lock", id)
                        .header("X-Api-Version", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OFFLINE"));
    }

    @Test
    void lockForMaintenance_WithoutVersion_ShouldReturnNotFound() throws Exception {
        Long id = 1L;
        mockMvc.perform(put("/connectors/{id}/maintenance-lock", id))
                .andExpect(status().isNotFound());
    }
}
