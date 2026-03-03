package edu.bank.domain.model;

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
        balance = balance.add(amount);
    }

    public Money balance() {
        return balance;
    }
}