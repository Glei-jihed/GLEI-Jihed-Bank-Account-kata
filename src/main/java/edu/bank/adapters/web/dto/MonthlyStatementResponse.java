package edu.bank.adapters.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record MonthlyStatementResponse(
        String accountId,
        String accountType,
        BigDecimal balanceAtIssue,
        Instant issuedAt,
        List<StatementOperationResponse> operations
) {}