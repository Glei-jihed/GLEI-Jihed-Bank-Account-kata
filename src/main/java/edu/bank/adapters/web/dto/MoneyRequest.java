package edu.bank.adapters.web.dto;

import java.math.BigDecimal;

public record MoneyRequest(
        BigDecimal amount
) {}