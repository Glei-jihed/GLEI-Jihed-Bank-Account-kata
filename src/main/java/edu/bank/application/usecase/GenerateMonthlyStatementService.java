package edu.bank.application.usecase;

import edu.bank.application.dto.MonthlyStatement;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.LoadOperationsPort;
import edu.bank.domain.model.AccountId;

public final class GenerateMonthlyStatementService implements GenerateMonthlyStatementQuery {

    private final LoadAccountPort loadAccountPort;
    private final LoadOperationsPort loadOperationsPort;
    private final ClockPort clockPort;

    public GenerateMonthlyStatementService(
            LoadAccountPort loadAccountPort,
            LoadOperationsPort loadOperationsPort,
            ClockPort clockPort
    ) {
        this.loadAccountPort = loadAccountPort;
        this.loadOperationsPort = loadOperationsPort;
        this.clockPort = clockPort;
    }

    @Override
    public MonthlyStatement generate(AccountId accountId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
