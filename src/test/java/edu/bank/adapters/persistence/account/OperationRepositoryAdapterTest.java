package edu.bank.adapters.persistence.account;

import edu.bank.adapters.persistence.adapter.OperationRepositoryAdapter;
import edu.bank.adapters.persistence.entity.OperationEntity;
import edu.bank.adapters.persistence.mapper.OperationEntityMapper;
import edu.bank.adapters.persistence.repository.OperationJpaRepository;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.enums.OperationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OperationRepositoryAdapterTest {

    @Autowired
    private OperationJpaRepository repository;

    @Test
    void should_load_operations_for_account_between_dates() {
        Instant now = Instant.now();
        Instant within = now.minus(5, ChronoUnit.DAYS);
        Instant outside = now.minus(40, ChronoUnit.DAYS);

        repository.save(new OperationEntity(
                "ACC-1",
                within,
                OperationType.DEPOSIT,
                new BigDecimal("100.00")
        ));

        repository.save(new OperationEntity(
                "ACC-1",
                outside,
                OperationType.WITHDRAWAL,
                new BigDecimal("50.00")
        ));

        OperationRepositoryAdapter adapter =
                new OperationRepositoryAdapter(repository, new OperationEntityMapper());

        List<?> operations = adapter.loadForAccountBetween(
                AccountId.of("ACC-1"),
                now.minus(30, ChronoUnit.DAYS),
                now
        );

        assertThat(operations).hasSize(1);
    }
}