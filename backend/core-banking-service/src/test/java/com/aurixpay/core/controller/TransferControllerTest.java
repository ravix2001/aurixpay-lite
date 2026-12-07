package com.aurixpay.core.controller;

import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class TransferControllerTest {

    @Mock
    private TransferService transferService;

    @InjectMocks
    private TransferController transferController;

    private MockMvc mockMvc;

    private final String email = "customer@example.com";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(transferController)
                .build();
    }

    @Test
    void transfer_shouldReturnSuccessfulTransaction() throws Exception {

        TransactionDTO response = new TransactionDTO();

        response.setId(UUID.randomUUID());
        response.setReference("AUR-123456789ABC");
        response.setSenderName("Test Customer");
        response.setBeneficiaryName("John Doe");
        response.setAmount(new BigDecimal("1500.00"));
        response.setStatus("COMPLETED");
        response.setDescription("Test transfer");

        when(transferService.transfer(
                eq(email), any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/transfers")
                        .principal(() -> email)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "beneficiaryId": "%s",
                                    "amount": 1500.00,
                                    "description": "Test transfer"
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.reference")
                        .value("AUR-123456789ABC"))
                .andExpect(jsonPath("$.status")
                        .value("COMPLETED"))
                .andExpect(jsonPath("$.senderName")
                        .value("Test Customer"))
                .andExpect(jsonPath("$.beneficiaryName")
                        .value("John Doe"))
                .andExpect(jsonPath("$.amount")
                        .value(1500.00));

        verify(transferService).transfer(
                eq(email), any());
    }
}
