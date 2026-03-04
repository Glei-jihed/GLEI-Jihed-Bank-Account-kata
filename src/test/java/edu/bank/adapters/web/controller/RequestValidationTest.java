package edu.bank.adapters.web.controller;

import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class RequestValidationTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DepositMoneyUseCase depositUseCase;

    @MockitoBean
    WithdrawMoneyUseCase withdrawUseCase;

    @MockitoBean
    GenerateMonthlyStatementQuery statementQuery;

    @Test
    void should_return_400_when_amount_is_missing() throws Exception {
        mockMvc.perform(post("/accounts/ACC-1/deposits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_return_400_when_amount_is_zero() throws Exception {
        mockMvc.perform(post("/accounts/ACC-1/deposits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "amount": 0.00 }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_return_400_when_amount_is_negative() throws Exception {
        mockMvc.perform(post("/accounts/ACC-1/deposits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "amount": -10.00 }
                                """))
                .andExpect(status().isBadRequest());
    }
}