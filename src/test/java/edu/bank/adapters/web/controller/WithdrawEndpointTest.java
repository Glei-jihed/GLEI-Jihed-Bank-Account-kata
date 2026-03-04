package edu.bank.adapters.web.controller;

import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class WithdrawEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DepositMoneyUseCase depositUseCase;

    @MockitoBean
    WithdrawMoneyUseCase withdrawUseCase;

    @MockitoBean
    GenerateMonthlyStatementQuery statementQuery;

    @Test
    void should_withdraw_money() throws Exception {

        mockMvc.perform(post("/accounts/ACC-1/withdrawals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 50.00
                                }
                                """))
                .andExpect(status().isOk());

        verify(withdrawUseCase)
                .withdraw(AccountId.of("ACC-1"), Money.of("50.00"));
    }
}