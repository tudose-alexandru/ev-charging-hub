package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CreateReservationDTO;
import org.example.dto.ReservationDTO;
import org.example.entity.enums.ReservationStatus;
import org.example.service.interfaces.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getReservation_ShouldReturnReservation() throws Exception {
        Long id = 1L;
        ReservationDTO dto = ReservationDTO.builder()
                .id(id)
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(reservationService.getReservation(id)).thenReturn(dto);

        mockMvc.perform(get("/reservations/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void createReservation_ShouldReturnCreated() throws Exception {
        CreateReservationDTO createDTO = CreateReservationDTO.builder()
                .userId(100L)
                .connectorId(200L)
                .startTs(OffsetDateTime.now())
                .endTs(OffsetDateTime.now().plusHours(1))
                .build();

        ReservationDTO responseDTO = ReservationDTO.builder()
                .id(1L)
                .status(ReservationStatus.PENDING)
                .build();

        when(reservationService.createReservation(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void createValidatedBooking_WithCorrectVersion_ShouldReturnCreated() throws Exception {
        CreateReservationDTO createDTO = CreateReservationDTO.builder()
                .userId(100L)
                .connectorId(200L)
                .startTs(OffsetDateTime.now())
                .endTs(OffsetDateTime.now().plusHours(1))
                .build();

        ReservationDTO responseDTO = ReservationDTO.builder()
                .id(1L)
                .status(ReservationStatus.CONFIRMED)
                .build();

        when(reservationService.createValidatedBooking(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/reservations/validated-booking")
                        .header("X-Api-Version", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void createValidatedBooking_WithoutVersion_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(post("/reservations/validated-booking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkUserEligibility_WithCorrectVersion_ShouldReturnTrue() throws Exception {
        when(reservationService.checkUserEligibility(100L)).thenReturn(true);

        mockMvc.perform(get("/reservations/user/100/eligibility")
                        .header("X-Api-Version", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true));
    }

    @Test
    void checkUserEligibility_WithoutVersion_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/reservations/user/100/eligibility"))
                .andExpect(status().isNotFound());
    }
}
