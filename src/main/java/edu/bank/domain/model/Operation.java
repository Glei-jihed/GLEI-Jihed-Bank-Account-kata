package edu.bank.domain.model;

import edu.bank.domain.model.enums.OperationType;

import java.time.Instant;
import java.util.Objects;

public record Operation(
        Instant occurredAt,
        OperationType type,
        Money amount
) {
    public Operation {
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
    }
}