package edu.bank.application;


import edu.bank.application.dto.MonthlyStatement;
import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.LoadOperationsPort;
import edu.bank.application.usecase.GenerateMonthlyStatementService;
import edu.bank.domain.model.*;

import edu.bank.domain.model.enums.AccountType;
import edu.bank.domain.model.enums.OperationType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GenerateMonthlyStatementServiceTest {

    @Test
    void should_return_operations_sorted_reverse_chronological_for_rolling_month() {
        Instant now = Instant.parse("2026-03-03T10:00:00Z");
        Instant withinMonth1 = now.minus(5, ChronoUnit.DAYS);
        Instant withinMonth2 = now.minus(10, ChronoUnit.DAYS);

        AccountId accountId = AccountId.of("ACC-ST-1");
        Account account = Account.openSavings(accountId, Money.of(1000));
        account.deposit(Money.of(200));

        List<Operation> ops = List.of(
                new Operation(withinMonth2, OperationType.DEPOSIT, Money.of(50)),
                new Operation(withinMonth1, OperationType.WITHDRAWAL, Money.of(20))
        );

        ClockPort clock = () -> now;
        LoadAccountPort loadAccountPort = id -> account;

        LoadOperationsPort loadOperationsPort =
                (id, from, to) -> ops;

        GenerateMonthlyStatementService service =
                new GenerateMonthlyStatementService(loadAccountPort, loadOperationsPort, clock);

        MonthlyStatement statement = service.generate(accountId);

        assertThat(statement.accountType()).isEqualTo(AccountType.SAVINGS);
        assertThat(statement.balanceAtIssue()).isEqualTo(Money.of(200));
        assertThat(statement.issuedAt()).isEqualTo(now);

        assertThat(statement.operations())
                .extracting(o -> o.occurredAt())
                .containsExactly(withinMonth1, withinMonth2);
    }

    @Test
    void should_request_operations_using_rolling_30_day_window() {
        Instant now = Instant.parse("2026-03-03T10:00:00Z");
        ClockPort clock = () -> now;

        AccountId accountId = AccountId.of("ACC-WINDOW-1");
        Account account = Account.openCurrent(accountId);

        LoadAccountPort loadAccountPort = id -> account;

        // Fake capturing arguments
        class CapturingLoadOperationsPort implements LoadOperationsPort {

            Instant capturedFrom;
            Instant capturedTo;

            @Override
            public List<Operation> loadForAccountBetween(AccountId id, Instant fromInclusive, Instant toInclusive) {
                this.capturedFrom = fromInclusive;
                this.capturedTo = toInclusive;
                return List.of();
            }
        }

        CapturingLoadOperationsPort capturingPort = new CapturingLoadOperationsPort();

        GenerateMonthlyStatementService service =
                new GenerateMonthlyStatementService(loadAccountPort, capturingPort, clock);

        service.generate(accountId);

        assertThat(capturingPort.capturedTo).isEqualTo(now);
        assertThat(capturingPort.capturedFrom)
                .isEqualTo(now.minus(30, ChronoUnit.DAYS));
    }
}
