package edu.bank.adapters.web.controller;

import edu.bank.application.dto.MonthlyStatement;
import edu.bank.application.dto.StatementOperation;
import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import edu.bank.domain.model.enums.AccountType;
import edu.bank.domain.model.enums.OperationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
class StatementEndpointTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DepositMoneyUseCase depositUseCase;

    @MockitoBean
    WithdrawMoneyUseCase withdrawUseCase;

    @MockitoBean
    GenerateMonthlyStatementQuery statementQuery;

    @Test
    void should_return_monthly_statement() throws Exception {
        MonthlyStatement statement = new MonthlyStatement(
                AccountType.CURRENT,
                Money.of("200.00"),
                Instant.parse("2026-03-03T10:00:00Z"),
                List.of(
                        new StatementOperation(
                                Instant.parse("2026-03-01T10:00:00Z"),
                                OperationType.DEPOSIT,
                                Money.of("50.00")
                        )
                )
        );

        when(statementQuery.generate(AccountId.of("ACC-1"))).thenReturn(statement);

        mockMvc.perform(get("/accounts/ACC-1/statement")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.accountId").value("ACC-1"))
                .andExpect(jsonPath("$.accountType").value("CURRENT"))
                .andExpect(jsonPath("$.balanceAtIssue").value(200.00))
                .andExpect(jsonPath("$.issuedAt").value("2026-03-03T10:00:00Z"))
                .andExpect(jsonPath("$.operations").isArray())
                .andExpect(jsonPath("$.operations[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$.operations[0].amount").value(50.00))
                .andExpect(jsonPath("$.operations[0].occurredAt").value("2026-03-01T10:00:00Z"));
    }
}