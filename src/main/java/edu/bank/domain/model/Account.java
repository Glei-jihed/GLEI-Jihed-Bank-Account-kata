package edu.bank.domain.model;

import edu.bank.domain.exception.DepositCeilingExceededException;
import edu.bank.domain.exception.InsufficientFundsException;
import edu.bank.domain.exception.OverdraftLimitExceededException;
import edu.bank.domain.model.enums.AccountType;

import java.math.BigDecimal;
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
                    Optional<Money> depositCeiling,
                    Money balance) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.overdraftLimit = Objects.requireNonNull(overdraftLimit, "overdraftLimit must not be null");
        this.depositCeiling = Objects.requireNonNull(depositCeiling, "depositCeiling must not be null");
        this.balance = Objects.requireNonNull(balance, "balance must not be null");
    }

    public static Account openCurrent(AccountId id) {
        return new Account(id, AccountType.CURRENT, Optional.empty(), Optional.empty(), Money.of(0));
    }

    public static Account openCurrentWithOverdraft(AccountId id, Money overdraftLimit) {
        Objects.requireNonNull(overdraftLimit, "overdraftLimit must not be null");
        if (!overdraftLimit.isPositive()) {
            throw new IllegalArgumentException("overdraftLimit must be positive");
        }
        return new Account(id, AccountType.CURRENT, Optional.of(overdraftLimit), Optional.empty(), Money.of(0));
    }

    public static Account openSavings(AccountId id, Money depositCeiling) {
        Objects.requireNonNull(depositCeiling, "depositCeiling must not be null");
        if (!depositCeiling.isPositive()) {
            throw new IllegalArgumentException("depositCeiling must be positive");
        }
        return new Account(id, AccountType.SAVINGS, Optional.empty(), Optional.of(depositCeiling), Money.of(0));
    }

    public static Account rehydrate(AccountId id,
                                    AccountType type,
                                    Money balance,
                                    Money overdraftLimit,
                                    Money depositCeiling) {

        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(balance, "balance must not be null");

        if (overdraftLimit != null && !overdraftLimit.isPositive()) {
            throw new IllegalArgumentException("overdraftLimit must be positive");
        }
        if (depositCeiling != null && !depositCeiling.isPositive()) {
            throw new IllegalArgumentException("depositCeiling must be positive");
        }

        if (type == AccountType.SAVINGS) {
            if (overdraftLimit != null) {
                throw new IllegalArgumentException("savings account cannot have an overdraft limit");
            }
            if (depositCeiling == null) {
                throw new IllegalArgumentException("savings account must have a deposit ceiling");
            }
            if (balance.isNegative()) {
                throw new IllegalArgumentException("savings account balance cannot be negative");
            }
        }

        if (type == AccountType.CURRENT && balance.isNegative()) {
            if (overdraftLimit == null) {
                throw new IllegalArgumentException("negative balance requires an overdraft limit");
            }
            Money minAllowed = overdraftLimit.negate();
            if (minAllowed.isGreaterThan(balance)) {
                throw new IllegalArgumentException("negative balance exceeds overdraft limit");
            }
        }

        return new Account(
                id,
                type,
                Optional.ofNullable(overdraftLimit),
                Optional.ofNullable(depositCeiling),
                balance
        );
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


    public String idValue() {
        return id.value();
    }

    public BigDecimal overdraftLimitOrNull() {
        return overdraftLimit.map(Money::amount).orElse(null);
    }

    public BigDecimal depositCeilingOrNull() {
        return depositCeiling.map(Money::amount).orElse(null);
    }
}