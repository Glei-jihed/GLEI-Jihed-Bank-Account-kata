package edu.bank.domain.model;

import edu.bank.domain.exception.DepositCeilingExceededException;
import edu.bank.domain.exception.InsufficientFundsException;
import edu.bank.domain.exception.OverdraftLimitExceededException;
import edu.bank.domain.model.enums.AccountType;

import java.util.Objects;
import java.util.Optional;

public final class Account {

    private final AccountId id;
    private final AccountType type;

    private final Optional<Money> overdraftLimit;
    private final Optional<Money> depositCeiling;


    private Money balance;

    private Account(AccountId id,
                    AccountType type,
                    Optional<Money> overdraftLimit,
                    Optional<Money> depositCeiling) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.overdraftLimit = Objects.requireNonNull(overdraftLimit, "overdraftLimit must not be null");
        this.depositCeiling = Objects.requireNonNull(depositCeiling, "depositCeiling must not be null");
        this.balance = Money.of(0);
    }

    public static Account openCurrent(AccountId id) {
        return new Account(id, AccountType.CURRENT, Optional.empty(), Optional.empty());
    }

    public static Account openCurrentWithOverdraft(AccountId id, Money overdraftLimit) {
        Objects.requireNonNull(overdraftLimit, "overdraftLimit must not be null");
        if (!overdraftLimit.isPositive()) {
            throw new IllegalArgumentException("overdraftLimit must be positive");
        }
        return new Account(id, AccountType.CURRENT, Optional.of(overdraftLimit), Optional.empty());
    }

    public static Account openSavings(AccountId id, Money depositCeiling) {
        Objects.requireNonNull(depositCeiling, "depositCeiling must not be null");
        if (!depositCeiling.isPositive()) {
            throw new IllegalArgumentException("depositCeiling must be positive");
        }
        return new Account(id, AccountType.SAVINGS, Optional.empty(), Optional.of(depositCeiling));
    }

    public void deposit(Money amount) {
        Objects.requireNonNull(amount, "deposit amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("deposit amount must be positive");
        }

        Money newBalance = balance.add(amount);

        if (type == AccountType.SAVINGS) {
            Money ceiling = depositCeiling.orElseThrow();
            if (newBalance.isGreaterThan(ceiling)) {
                throw new DepositCeilingExceededException();
            }
        }

        balance = newBalance;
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

        if (type == AccountType.SAVINGS) {
            throw new InsufficientFundsException();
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

    public AccountType type() {
        return type;
    }
}