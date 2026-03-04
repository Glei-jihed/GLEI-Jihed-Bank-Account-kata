package edu.bank.application;

import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.SaveAccountPort;
import edu.bank.application.port.out.SaveOperationPort;
import edu.bank.application.usecase.DepositMoneyService;
import edu.bank.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DepositeMoneyServiceTest {

    @Test
    void should_deposit_money_and_record_operation() {
        AccountId accountId = AccountId.of("ACC-1");
        Money amount = Money.of("100.00");

        Account account = Account.openCurrent(accountId);

        LoadAccountPort loadAccountPort = mock(LoadAccountPort.class);
        SaveAccountPort saveAccountPort = mock(SaveAccountPort.class);
        SaveOperationPort saveOperationPort = mock(SaveOperationPort.class);

        ClockPort clockPort = () -> Instant.parse("2026-03-03T10:00:00Z");

        when(loadAccountPort.load(accountId)).thenReturn(account);

        DepositMoneyService service =
                new DepositMoneyService(loadAccountPort, saveAccountPort, saveOperationPort, clockPort);

        service.deposit(accountId, amount);

        verify(saveAccountPort).save(account);
        verify(saveOperationPort).save(eq(accountId), any(Operation.class));
        verifyNoMoreInteractions(saveAccountPort, saveOperationPort);
    }
}