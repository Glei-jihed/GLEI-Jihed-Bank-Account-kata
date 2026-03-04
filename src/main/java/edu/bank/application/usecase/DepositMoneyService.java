package edu.bank.application.usecase;

import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.SaveAccountPort;
import edu.bank.application.port.out.SaveOperationPort;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;

import java.util.Objects;

public final class DepositMoneyService implements DepositMoneyUseCase {

    private final LoadAccountPort loadAccountPort;
    private final SaveAccountPort saveAccountPort;
    private final SaveOperationPort saveOperationPort;
    private final ClockPort clockPort;

    public DepositMoneyService(
            LoadAccountPort loadAccountPort,
            SaveAccountPort saveAccountPort,
            SaveOperationPort saveOperationPort,
            ClockPort clockPort
    ) {
        this.loadAccountPort = Objects.requireNonNull(loadAccountPort);
        this.saveAccountPort = Objects.requireNonNull(saveAccountPort);
        this.saveOperationPort = Objects.requireNonNull(saveOperationPort);
        this.clockPort = Objects.requireNonNull(clockPort);
    }

    @Override
    public void deposit(AccountId accountId, Money amount) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}