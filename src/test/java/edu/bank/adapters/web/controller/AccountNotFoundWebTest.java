package edu.bank.adapters.web.controller;

import edu.bank.adapters.web.handler.GlobalExceptionHandler;
import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import edu.bank.domain.exception.AccountNotFoundException;
import edu.bank.domain.model.AccountId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import(GlobalExceptionHandler.class)
class AccountNotFoundWebTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DepositMoneyUseCase depositUseCase;

    @MockitoBean
    WithdrawMoneyUseCase withdrawUseCase;

    @MockitoBean
    GenerateMonthlyStatementQuery statementQuery;

    @Test
    void should_return_404_when_account_not_found() throws Exception {
        when(statementQuery.generate(AccountId.of("ACC-MISSING")))
                .thenThrow(new AccountNotFoundException("ACC-MISSING"));

        mockMvc.perform(get("/accounts/ACC-MISSING/statement"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Account not found: ACC-MISSING"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}