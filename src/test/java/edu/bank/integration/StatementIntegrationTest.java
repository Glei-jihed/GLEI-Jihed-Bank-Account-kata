package edu.bank.integration;

import edu.bank.adapters.persistence.entity.AccountEntity;
import edu.bank.adapters.persistence.entity.OperationEntity;
import edu.bank.adapters.persistence.repository.AccountJpaRepository;
import edu.bank.adapters.persistence.repository.OperationJpaRepository;
import edu.bank.domain.model.enums.AccountType;
import edu.bank.domain.model.enums.OperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StatementIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    AccountJpaRepository accountRepository;

    @Autowired
    OperationJpaRepository operationRepository;

    @BeforeEach
    void setUp() {
        operationRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void statement_should_return_operations_sorted_desc_by_date() throws Exception {

        accountRepository.save(new AccountEntity(
                "ACC-ST-1",
                AccountType.CURRENT,
                new BigDecimal("200.00"),
                null,
                null
        ));

        Instant older = Instant.parse("2026-02-20T10:00:00Z");
        Instant newer = Instant.parse("2026-03-01T10:00:00Z");


        operationRepository.save(new OperationEntity(
                "ACC-ST-1",
                older,
                OperationType.DEPOSIT,
                new BigDecimal("50.00")
        ));
        operationRepository.save(new OperationEntity(
                "ACC-ST-1",
                newer,
                OperationType.WITHDRAWAL,
                new BigDecimal("20.00")
        ));


        mockMvc.perform(get("/accounts/ACC-ST-1/statement")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value("ACC-ST-1"))
                .andExpect(jsonPath("$.accountType").value("CURRENT"))
                .andExpect(jsonPath("$.balanceAtIssue").value(200.00))
                .andExpect(jsonPath("$.operations").isArray())
                .andExpect(jsonPath("$.operations[0].occurredAt").value("2026-03-01T10:00:00Z"))
                .andExpect(jsonPath("$.operations[1].occurredAt").value("2026-02-20T10:00:00Z"));
    }
}