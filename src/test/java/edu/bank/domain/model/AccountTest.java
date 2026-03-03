package edu.bank.domain.model;

import edu.bank.domain.exception.DepositCeilingExceededException;
import edu.bank.domain.exception.InsufficientFundsException;
import edu.bank.domain.exception.OverdraftLimitExceededException;
import edu.bank.domain.model.testsupport.AccountFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class AccountTest {

    @Test
    void deposit_increases_balance() {
        Account account = AccountFixture.aCurrentAccount();

        account.deposit(Money.of(100));

        assertThat(account.balance()).isEqualTo(Money.of(100));
    }

    @Test
    void deposit_should_reject_zero_amount() {
        Account account = AccountFixture.aCurrentAccount();

        assertThatThrownBy(() -> account.deposit(Money.of(0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deposit_should_reject_negative_amount() {
        Account account = AccountFixture.aCurrentAccount();

        assertThatThrownBy(() -> account.deposit(Money.of(-10)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void withdraw_decreases_balance_when_sufficient_funds() {
        Account account = AccountFixture.aCurrentAccount();
        account.deposit(Money.of(100));

        account.withdraw(Money.of(40));

        assertThat(account.balance()).isEqualTo(Money.of(60));
    }

    @Test
    void withdraw_should_reject_when_insufficient_funds() {
        Account account = AccountFixture.aCurrentAccount();
        account.deposit(Money.of(50));

        assertThatThrownBy(() -> account.withdraw(Money.of(60)))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void withdraw_should_allow_negative_balance_within_overdraft_limit() {
        Account account = Account.openCurrentWithOverdraft(AccountId.of("ACC-OD-1"), Money.of(100));
        account.deposit(Money.of(50));

        account.withdraw(Money.of(120));

        assertThat(account.balance()).isEqualTo(Money.of(-70));
    }

    @Test
    void withdraw_should_reject_when_overdraft_limit_exceeded() {
        Account account = Account.openCurrentWithOverdraft(AccountId.of("ACC-OD-2"), Money.of(100));
        account.deposit(Money.of(50));

        assertThatThrownBy(() -> account.withdraw(Money.of(200)))
                .isInstanceOf(OverdraftLimitExceededException.class);
    }

    @Test
    void savings_account_should_reject_deposit_exceeding_ceiling() {
        Account savings = Account.openSavings(AccountId.of("SAV-1"), Money.of(100)); // ceiling = 100.00
        savings.deposit(Money.of(80));

        assertThatThrownBy(() -> savings.deposit(Money.of(30)))
                .isInstanceOf(DepositCeilingExceededException.class);
    }

    @Test
    void savings_account_should_reject_withdrawal_leading_to_negative_balance() {
        Account savings = Account.openSavings(AccountId.of("SAV-2"), Money.of(100));
        savings.deposit(Money.of(50));

        assertThatThrownBy(() -> savings.withdraw(Money.of(60)))
                .isInstanceOf(InsufficientFundsException.class);
    }
}
