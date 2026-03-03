package edu.bank.domain.model;

import java.util.Objects;

public record AccountId(String value) {

    public AccountId {
        Objects.requireNonNull(value);
        if (value.isBlank()) {
            throw new IllegalArgumentException("AccountId cannot be blank");
        }
    }

    public static AccountId of(String value) {
        return new AccountId(value);
    }
}
