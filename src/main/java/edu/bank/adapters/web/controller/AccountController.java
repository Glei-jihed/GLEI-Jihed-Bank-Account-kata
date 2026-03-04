package edu.bank.adapters.web.controller;

import edu.bank.adapters.web.dto.MoneyRequest;
import edu.bank.adapters.web.dto.MonthlyStatementResponse;
import edu.bank.adapters.web.mapper.StatementResponseMapper;
import edu.bank.adapters.web.mapper.WebMoneyMapper;
import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST adapter exposing account operations.
 *
 */
@Tag(name = "Accounts", description = "Account operations (deposit, withdrawal, rolling monthly statement)")
@RestController
@RequestMapping(value = "/accounts", produces = MediaType.APPLICATION_JSON_VALUE)
public class AccountController {

    private final DepositMoneyUseCase depositMoneyUseCase;
    private final WithdrawMoneyUseCase withdrawMoneyUseCase;
    private final GenerateMonthlyStatementQuery statementQuery;

    private final WebMoneyMapper moneyMapper = new WebMoneyMapper();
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

    /**
     * Deposit money into an account.
     *
     */
    @Operation(
            summary = "Deposit money",
            description = "Adds money to the account identified by accountId."
    )
    @ApiResponse(responseCode = "200", description = "Deposit completed")
    @ApiResponse(responseCode = "400", description = "Invalid request body",
            content = @Content(schema = @Schema(example = """
                    {"code":"VALIDATION_ERROR","message":"amount: amount is required","timestamp":"2026-03-03T10:00:00Z"}
                    """)))
    @ApiResponse(responseCode = "422", description = "Business rule violation",
            content = @Content(schema = @Schema(example = """
                    {"code":"BUSINESS_RULE_VIOLATION","message":"Deposit ceiling exceeded","timestamp":"2026-03-03T10:00:00Z"}
                    """)))
    @PostMapping(value = "/{accountId}/deposits", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deposit(
            @PathVariable String accountId,
            @RequestBody @Valid @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MoneyRequest.class),
                            examples = @ExampleObject(value = """
                                    { "amount": 100.00 }
                                    """)
                    )
            ) MoneyRequest request
    ) {
        AccountId id = AccountId.of(accountId);
        Money amount = moneyMapper.toDomain(request.amount());

        depositMoneyUseCase.deposit(id, amount);

        return ResponseEntity.ok().build();
    }

    /**
     * Withdraw money from an account.
     *
     */
    @Operation(
            summary = "Withdraw money",
            description = "Removes money from the account identified by accountId."
    )
    @ApiResponse(responseCode = "200", description = "Withdrawal completed")
    @ApiResponse(responseCode = "400", description = "Invalid request body",
            content = @Content(schema = @Schema(example = """
                    {"code":"VALIDATION_ERROR","message":"amount: amount must be greater than 0","timestamp":"2026-03-03T10:00:00Z"}
                    """)))
    @ApiResponse(responseCode = "422", description = "Business rule violation",
            content = @Content(schema = @Schema(example = """
                    {"code":"BUSINESS_RULE_VIOLATION","message":"Insufficient funds","timestamp":"2026-03-03T10:00:00Z"}
                    """)))
    @PostMapping(value = "/{accountId}/withdrawals", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> withdraw(
            @PathVariable String accountId,
            @RequestBody @Valid @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MoneyRequest.class),
                            examples = @ExampleObject(value = """
                                    { "amount": 40.00 }
                                    """)
                    )
            ) MoneyRequest request
    ) {
        AccountId id = AccountId.of(accountId);
        Money amount = moneyMapper.toDomain(request.amount());

        withdrawMoneyUseCase.withdraw(id, amount);

        return ResponseEntity.ok().build();
    }

    /**
     * Get a rolling monthly statement (rolling window managed by the application layer).
     */
    @Operation(
            summary = "Get rolling monthly statement",
            description = "Returns account statement for a rolling month window. Operations are returned in reverse chronological order."
    )
    @ApiResponse(responseCode = "200", description = "Statement returned")
    @ApiResponse(responseCode = "422", description = "Business rule violation",
            content = @Content(schema = @Schema(example = """
                    {"code":"BUSINESS_RULE_VIOLATION","message":"...","timestamp":"2026-03-03T10:00:00Z"}
                    """)))
    @GetMapping("/{accountId}/statement")
    public ResponseEntity<MonthlyStatementResponse> statement(@PathVariable String accountId) {
        var statement = statementQuery.generate(AccountId.of(accountId));
        return ResponseEntity.ok(statementMapper.toResponse(accountId, statement));
    }
}