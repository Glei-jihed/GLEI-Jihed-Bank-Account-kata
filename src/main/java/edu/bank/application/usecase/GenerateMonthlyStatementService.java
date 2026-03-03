package edu.bank.application.usecase;

import edu.bank.application.dto.MonthlyStatement;
import edu.bank.application.dto.StatementOperation;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.LoadOperationsPort;
import edu.bank.domain.model.Account;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Operation;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class GenerateMonthlyStatementService implements GenerateMonthlyStatementQuery {

    private final LoadAccountPort loadAccountPort;
    private final LoadOperationsPort loadOperationsPort;
    private final ClockPort clockPort;

    public GenerateMonthlyStatementService(
            LoadAccountPort loadAccountPort,
            LoadOperationsPort loadOperationsPort,
            ClockPort clockPort
    ) {
        this.loadAccountPort = Objects.requireNonNull(loadAccountPort);
        this.loadOperationsPort = Objects.requireNonNull(loadOperationsPort);
        this.clockPort = Objects.requireNonNull(clockPort);
    }

    @Override
    public MonthlyStatement generate(AccountId accountId) {
        Objects.requireNonNull(accountId, "accountId must not be null");

        Instant issuedAt = clockPort.now();

        Instant fromInclusive = issuedAt.minus(30, ChronoUnit.DAYS);
        Instant toInclusive = issuedAt;

        Account account = loadAccountPort.load(accountId);

        List<StatementOperation> operations = loadOperationsPort
                .loadForAccountBetween(accountId, fromInclusive, toInclusive)
                .stream()
                .sorted(Comparator.comparing(Operation::occurredAt).reversed())
                .map(op -> new StatementOperation(op.occurredAt(), op.type(), op.amount()))
                .toList();

        return new MonthlyStatement(
                account.type(),
                account.balance(),
                issuedAt,
                operations
        );
    }
}