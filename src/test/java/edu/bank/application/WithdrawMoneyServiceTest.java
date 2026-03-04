package edu.bank.application;

import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.SaveAccountPort;
import edu.bank.application.port.out.SaveOperationPort;
import edu.bank.application.usecase.WithdrawMoneyService;
import edu.bank.domain.model.Account;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import edu.bank.domain.model.Operation;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WithdrawMoneyServiceTest {

    @Test
    void should_withdraw_money_and_record_operation() {
        AccountId accountId = AccountId.of("ACC-1");
        Money amount = Money.of("40.00");

        Account account = Account.openCurrent(accountId);
        account.deposit(Money.of("100.00"));

        LoadAccountPort loadAccountPort = mock(LoadAccountPort.class);
        SaveAccountPort saveAccountPort = mock(SaveAccountPort.class);
        SaveOperationPort saveOperationPort = mock(SaveOperationPort.class);

        ClockPort clockPort = () -> Instant.parse("2026-03-03T10:00:00Z");

        when(loadAccountPort.load(accountId)).thenReturn(account);

        WithdrawMoneyService service =
                new WithdrawMoneyService(loadAccountPort, saveAccountPort, saveOperationPort, clockPort);

        service.withdraw(accountId, amount);

        verify(saveAccountPort).save(account);
        verify(saveOperationPort).save(eq(accountId), any(Operation.class));
        verifyNoMoreInteractions(saveAccountPort, saveOperationPort);
    }
}