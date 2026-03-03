package edu.bank.domain.model;

import edu.bank.domain.exception.InsufficientFundsException;
import edu.bank.domain.exception.OverdraftLimitExceededException;

import java.util.Objects;
import java.util.Optional;

public final class Account {

    private final AccountId id;
    private final Optional<Money> overdraftLimit;
    private Money balance;

    private Account(AccountId id, Optional<Money> overdraftLimit) {
        this.id = id;
        this.overdraftLimit = overdraftLimit;
        this.balance = Money.of(0);
    }

    public static Account openCurrent(AccountId id) {
        return new Account(id, Optional.empty());
    }

    public static Account openCurrentWithOverdraft(AccountId id, Money overdraftLimit) {
        Objects.requireNonNull(overdraftLimit, "overdraftLimit must not be null");
        if (!overdraftLimit.isPositive()) {
            throw new IllegalArgumentException("overdraftLimit must be positive");
        }
        return new Account(id, Optional.of(overdraftLimit));
    }

    public void deposit(Money amount) {
        Objects.requireNonNull(amount, "deposit amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("deposit amount must be positive");
        }
        balance = balance.add(amount);
    }

    public static Account openSavings(AccountId id, Money depositCeiling) {
        // TODO : i should implement the logic to validate the tests
        return new Account(id, Optional.empty());
    }

    public void withdraw(Money amount) {
        Objects.requireNonNull(amount, "withdraw amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("withdraw amount must be positive");
        }

        Money newBalance = balance.subtract(amount);
        if (!newBalance.isNegative()) {
            balance = newBalance;
            return;
        }

        Money allowedMinBalance = overdraftLimit
                .map(Money::negate)
                .orElseThrow(InsufficientFundsException::new);

        if (allowedMinBalance.isGreaterThan(newBalance)) {
            throw new OverdraftLimitExceededException();
        }

        balance = newBalance;
    }

    public Money balance() {
        return balance;
    }
}