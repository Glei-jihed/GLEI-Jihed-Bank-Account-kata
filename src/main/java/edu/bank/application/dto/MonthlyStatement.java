package edu.bank.application.dto;

import edu.bank.domain.model.Money;
import edu.bank.domain.model.enums.AccountType;

import java.time.Instant;
import java.util.List;

public record MonthlyStatement(
        AccountType accountType,
        Money balanceAtIssue,
        Instant issuedAt,
        List<StatementOperation> operations
) {}