package edu.bank.integration;

import edu.bank.adapters.persistence.entity.AccountEntity;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DepositIntegrationTest {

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
    void deposit_should_update_balance_and_persist_operation() throws Exception {
        accountRepository.save(new AccountEntity(
                "ACC-INT-1",
                AccountType.CURRENT,
                new BigDecimal("0.00"),
                null,
                null
        ));


        mockMvc.perform(post("/accounts/ACC-INT-1/deposits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "amount": 200.00 }
                                """))
                .andExpect(status().isOk());


        var updated = accountRepository.findById("ACC-INT-1").orElseThrow();
        assertThat(updated.getBalance()).isEqualByComparingTo("200.00");


        var ops = operationRepository.findAll();
        assertThat(ops).hasSize(1);
        assertThat(ops.get(0).getAccountId()).isEqualTo("ACC-INT-1");
        assertThat(ops.get(0).getType()).isEqualTo(OperationType.DEPOSIT);
        assertThat(ops.get(0).getAmount()).isEqualByComparingTo("200.00");
    }
}