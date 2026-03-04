package edu.bank.adapters.web.mapper;

import edu.bank.adapters.web.dto.MonthlyStatementResponse;
import edu.bank.adapters.web.dto.StatementOperationResponse;
import edu.bank.application.dto.MonthlyStatement;

import java.util.Objects;

public class StatementResponseMapper {

    private final WebMoneyMapper moneyMapper = new WebMoneyMapper();

    public MonthlyStatementResponse toResponse(String accountId, MonthlyStatement statement) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(statement, "statement must not be null");

        return new MonthlyStatementResponse(
                accountId,
                statement.accountType().name(),
                moneyMapper.toApi(statement.balanceAtIssue()),
                statement.issuedAt(),
                statement.operations().stream()
                        .map(op -> new StatementOperationResponse(
                                op.occurredAt(),
                                op.type().name(),
                                moneyMapper.toApi(op.amount())
                        ))
                        .toList()
        );
    }
}