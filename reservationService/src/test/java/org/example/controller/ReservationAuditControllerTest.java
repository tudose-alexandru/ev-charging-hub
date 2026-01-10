package org.example.controller;

import org.example.dto.ReservationAuditDTO;
import org.example.service.interfaces.ReservationAuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationAuditController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class ReservationAuditControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationAuditService reservationAuditService;

    @Test
    void getAuditHistory_ShouldReturnList() throws Exception {
        Long reservationId = 1L;
        ReservationAuditDTO dto = ReservationAuditDTO.builder()
                .id(10L)
                .reservationId(reservationId)
                .newStatus("CONFIRMED")
                .build();

        when(reservationAuditService.getAuditHistory(reservationId)).thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/reservations/{reservationId}/audit", reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10L))
                .andExpect(jsonPath("$[0].newStatus").value("CONFIRMED"));
    }
}
