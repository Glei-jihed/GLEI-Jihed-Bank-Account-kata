package edu.bank.domain.model;

import edu.bank.domain.exception.InsufficientFundsException;

import java.util.Objects;

public final class Account {

    private final AccountId id;
    private Money balance;

    private Account(AccountId id) {
        this.id = id;
        this.balance = Money.of(0);
    }

    public static Account openCurrent(AccountId id) {
        return new Account(id);
    }

    public void deposit(Money amount) {
        Objects.requireNonNull(amount, "deposit amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("deposit amount must be positive");
        }
        balance = balance.add(amount);
    }

    public void withDraw(Money amount) {

        // TODO i should edit this logic to implement the overdraft limit logic
        Objects.requireNonNull(amount, "withdraw amount must not be null");
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("withdraw amount must be positive");
        }

        Money newBalance = balance.subtract(amount);
        if (newBalance.isNegative()) {
            throw new InsufficientFundsException();
        }

        balance = newBalance;
    }

    public static Account openCurrentWithOverdraft(AccountId id, Money overdraftLimit) {
        return new Account(id);
    }

    public Money balance() {
        return balance;
    }
}