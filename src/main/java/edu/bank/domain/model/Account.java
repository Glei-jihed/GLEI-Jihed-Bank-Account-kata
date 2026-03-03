package edu.bank.domain.model;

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
        // TODO :i should add the logic to validate the test
    }

    public Money balance() {
        return balance;
    }

}