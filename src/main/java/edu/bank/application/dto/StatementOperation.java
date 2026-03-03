package edu.bank.application.dto;

import edu.bank.domain.model.Money;
import edu.bank.domain.model.enums.OperationType;

import java.time.Instant;

public record StatementOperation(
        Instant occurredAt,
        OperationType type,
        Money amount
) {}