package edu.bank.adapters.web.controller;

import edu.bank.adapters.web.dto.MoneyRequest;
import edu.bank.adapters.web.dto.MonthlyStatementResponse;
import edu.bank.adapters.web.mapper.StatementResponseMapper;
import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final DepositMoneyUseCase depositMoneyUseCase;
    private final WithdrawMoneyUseCase withdrawMoneyUseCase;
    private final GenerateMonthlyStatementQuery statementQuery;

    private final StatementResponseMapper statementMapper = new StatementResponseMapper();

    public AccountController(
            DepositMoneyUseCase depositMoneyUseCase,
            WithdrawMoneyUseCase withdrawMoneyUseCase,
            GenerateMonthlyStatementQuery statementQuery
    ) {
        this.depositMoneyUseCase = depositMoneyUseCase;
        this.withdrawMoneyUseCase = withdrawMoneyUseCase;
        this.statementQuery = statementQuery;
    }

    @PostMapping("/{accountId}/deposits")
    public ResponseEntity<Void> deposit(
            @PathVariable String accountId,
            @RequestBody MoneyRequest request
    ) {
        depositMoneyUseCase.deposit(
                AccountId.of(accountId),
                Money.of(request.amount().toPlainString())
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{accountId}/withdrawals")
    public ResponseEntity<Void> withdraw(
            @PathVariable String accountId,
            @RequestBody MoneyRequest request
    ) {
        withdrawMoneyUseCase.withdraw(
                AccountId.of(accountId),
                Money.of(request.amount().toPlainString())
        );
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{accountId}/statement")
    public ResponseEntity<MonthlyStatementResponse> statement(@PathVariable String accountId) {
        var statement = statementQuery.generate(AccountId.of(accountId));
        return ResponseEntity.ok(statementMapper.toResponse(accountId, statement));
    }
}