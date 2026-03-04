package edu.bank.adapters.web.controller;

import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import edu.bank.domain.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class ErrorHandlingTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    WithdrawMoneyUseCase withdrawUseCase;

    @MockitoBean
    DepositMoneyUseCase depositUseCase;

    @MockitoBean
    GenerateMonthlyStatementQuery statementQuery;

    @Test
    void should_return_422_when_insufficient_funds() throws Exception {

        doThrow(new InsufficientFundsException())
                .when(withdrawUseCase)
                .withdraw(any(), any());

        mockMvc.perform(post("/accounts/ACC-1/withdrawals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "amount": 1000.00
                        }
                        """))
                .andExpect(status().isUnprocessableEntity());
    }
}