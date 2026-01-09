package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.SessionCloseDTO;
import org.example.dto.SessionCreateDTO;
import org.example.dto.SessionDTO;
import org.example.entity.Session;
import org.example.mapper.InvoiceMapper;
import org.example.mapper.SessionMapper;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.ISessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SessionController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class SessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ISessionService sessionService;

    @MockBean
    private IInvoiceService invoiceService;

    @MockBean
    private SessionMapper sessionMapper;

    @MockBean
    private InvoiceMapper invoiceMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void openSession_ShouldReturnSessionDTO() throws Exception {
        SessionCreateDTO request = new SessionCreateDTO(100L, 1L);
        Session session = new Session();
        SessionDTO responseDTO = SessionDTO.builder().reservationId(100L).build();

        when(sessionMapper.toEntity(any(SessionCreateDTO.class))).thenReturn(session);
        when(sessionService.openSession(any(Session.class))).thenReturn(session);
        when(sessionMapper.toDTO(any(Session.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/sessions/open")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId").value(100));
    }

    @Test
    void closeAndBill_ShouldReturnInvoiceDTO() throws Exception {
        Long sessionId = 1L;
        SessionCloseDTO request = new SessionCloseDTO(new BigDecimal("10.5"), OffsetDateTime.now());
        Session session = new Session();

        when(sessionService.closeSession(eq(sessionId), any(BigDecimal.class), any(OffsetDateTime.class)))
                .thenReturn(session);

        mockMvc.perform(post("/sessions/{id}/close", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
