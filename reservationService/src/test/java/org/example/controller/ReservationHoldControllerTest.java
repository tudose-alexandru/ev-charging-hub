package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CreateReservationHoldDTO;
import org.example.dto.ReservationHoldDTO;
import org.example.service.interfaces.ReservationHoldService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationHoldController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class ReservationHoldControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationHoldService reservationHoldService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getHold_ShouldReturnHold() throws Exception {
        Long id = 1L;
        ReservationHoldDTO dto = ReservationHoldDTO.builder()
                .id(id)
                .userId(100L)
                .build();

        when(reservationHoldService.getHold(id)).thenReturn(dto);

        mockMvc.perform(get("/reservation-holds/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.userId").value(100));
    }

    @Test
    void createHold_ShouldReturnCreated() throws Exception {
        CreateReservationHoldDTO createDTO = CreateReservationHoldDTO.builder()
                .userId(100L)
                .connectorId(200L)
                .startTs(OffsetDateTime.now())
                .endTs(OffsetDateTime.now().plusHours(1))
                .expiresAt(OffsetDateTime.now().plusMinutes(15))
                .build();

        ReservationHoldDTO responseDTO = ReservationHoldDTO.builder()
                .id(1L)
                .userId(100L)
                .build();

        when(reservationHoldService.createHold(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/reservation-holds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }
}
