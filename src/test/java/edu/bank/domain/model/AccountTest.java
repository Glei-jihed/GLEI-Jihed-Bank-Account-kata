package edu.bank.domain.model;

import edu.bank.testsupport.AccountFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTest {

    @Test
    void deposit_increases_balance() {
        Account account = AccountFixture.aCurrentAccount();

        account.deposit(Money.of(100));

        assertThat(account.balance()).isEqualTo(Money.of(100));
    }
}
