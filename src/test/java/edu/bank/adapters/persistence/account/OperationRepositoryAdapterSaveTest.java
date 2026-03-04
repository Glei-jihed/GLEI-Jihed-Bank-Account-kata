package edu.bank.adapters.persistence.account;

import edu.bank.adapters.persistence.adapter.OperationRepositoryAdapter;
import edu.bank.adapters.persistence.mapper.OperationEntityMapper;
import edu.bank.adapters.persistence.repository.OperationJpaRepository;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import edu.bank.domain.model.Operation;
import edu.bank.domain.model.enums.OperationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;


import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OperationRepositoryAdapterSaveTest {

    @Autowired
    private OperationJpaRepository repository;

    @Test
    void should_persist_operation_via_adapter() {
        OperationRepositoryAdapter adapter =
                new OperationRepositoryAdapter(repository, new OperationEntityMapper());

        AccountId accountId = AccountId.of("ACC-OP-1");
        Instant occurredAt = Instant.parse("2026-03-03T10:00:00Z");

        Operation operation = new Operation(
                occurredAt,
                OperationType.DEPOSIT,
                Money.of("100.00")
        );

        adapter.save(accountId, operation);

        var persisted = repository.findAll();
        assertThat(persisted).hasSize(1);
        assertThat(persisted.get(0).getAccountId()).isEqualTo("ACC-OP-1");
        assertThat(persisted.get(0).getOccurredAt()).isEqualTo(occurredAt);
        assertThat(persisted.get(0).getType()).isEqualTo(OperationType.DEPOSIT);
        assertThat(persisted.get(0).getAmount()).isEqualByComparingTo("100.00");
    }
}