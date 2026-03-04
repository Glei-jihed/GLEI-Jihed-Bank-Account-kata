package edu.bank.adapters.web.controller;

import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
@Import(edu.bank.adapters.web.handler.GlobalExceptionHandler.class)
class ValidationErrorResponseTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DepositMoneyUseCase depositUseCase;

    @MockitoBean
    WithdrawMoneyUseCase withdrawUseCase;

    @MockitoBean
    GenerateMonthlyStatementQuery statementQuery;

    @Test
    void should_return_structured_error_when_amount_missing() throws Exception {
        mockMvc.perform(post("/accounts/ACC-1/deposits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }
}