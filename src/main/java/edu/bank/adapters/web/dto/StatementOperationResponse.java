package edu.bank.adapters.web.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StatementOperationResponse(
        Instant occurredAt,
        String type,
        BigDecimal amount
) {}