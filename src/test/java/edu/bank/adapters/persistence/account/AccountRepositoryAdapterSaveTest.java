package edu.bank.adapters.persistence.account;

import edu.bank.adapters.persistence.adapter.AccountRepositoryAdapter;
import edu.bank.adapters.persistence.entity.AccountEntity;
import edu.bank.adapters.persistence.mapper.AccountEntityMapper;
import edu.bank.adapters.persistence.repository.AccountJpaRepository;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import edu.bank.domain.model.enums.AccountType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AccountRepositoryAdapterSaveTest {

    @Autowired
    private AccountJpaRepository repository;

    @Test
    void should_save_updated_account_balance() {
        repository.save(new AccountEntity(
                "ACC-SAVE-1",
                AccountType.CURRENT,
                new BigDecimal("0.00"),
                null,
                null
        ));

        AccountRepositoryAdapter adapter =
                new AccountRepositoryAdapter(repository, new AccountEntityMapper());

        var account = adapter.load(AccountId.of("ACC-SAVE-1"));
        account.deposit(Money.of(50));

        adapter.save(account);

        var reloaded = repository.findById("ACC-SAVE-1").orElseThrow();
        assertThat(reloaded.getBalance()).isEqualByComparingTo(new BigDecimal("50.00"));
    }
}