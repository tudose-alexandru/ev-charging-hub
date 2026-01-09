package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.InvoiceCreateDTO;
import org.example.dto.InvoiceDTO;
import org.example.dto.PaymentAttemptDTO;
import org.example.entity.Invoice;
import org.example.entity.PaymentAttempt;
import org.example.mapper.InvoiceMapper;
import org.example.mapper.PaymentAttemptMapper;
import org.example.service.interfaces.IInvoiceService;
import org.example.service.interfaces.IPaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InvoiceController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.test.context.ActiveProfiles("test")
class InvoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IInvoiceService invoiceService;

    @MockBean
    private IPaymentService paymentService;

    @MockBean
    private InvoiceMapper invoiceMapper;

    @MockBean
    private PaymentAttemptMapper paymentAttemptMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void list_ShouldReturnInvoices() throws Exception {
        Invoice invoice = new Invoice();
        InvoiceDTO dto = InvoiceDTO.builder().amount(new BigDecimal("10.00")).build();

        when(invoiceService.list()).thenReturn(Collections.singletonList(invoice));
        when(invoiceMapper.toDTO(any())).thenReturn(dto);

        mockMvc.perform(get("/invoices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value(10.00));
    }

    @Test
    void getById_ShouldReturnInvoice() throws Exception {
        Long id = 1L;
        Invoice invoice = new Invoice();
        InvoiceDTO dto = InvoiceDTO.builder().amount(new BigDecimal("15.00")).build();

        when(invoiceService.getById(id)).thenReturn(invoice);
        when(invoiceMapper.toDTOWithLines(any())).thenReturn(dto);

        mockMvc.perform(get("/invoices/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(15.00));
    }

    @Test
    void pay_ShouldReturnPaymentAttempt() throws Exception {
        Long id = 1L;
        InvoiceCreateDTO request = new InvoiceCreateDTO(new BigDecimal("10.00"), "STRIPE", "payload");
        PaymentAttempt attempt = new PaymentAttempt();
        PaymentAttemptDTO responseDTO = PaymentAttemptDTO.builder().provider("STRIPE").build();

        when(paymentService.payInvoice(eq(id), any(), any(), any())).thenReturn(attempt);
        when(paymentAttemptMapper.toDTO(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/invoices/{id}/pay", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("STRIPE"));
    }
}
