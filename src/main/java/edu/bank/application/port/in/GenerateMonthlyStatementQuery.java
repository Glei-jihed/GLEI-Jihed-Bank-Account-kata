package edu.bank.application.port.in;

import edu.bank.application.dto.MonthlyStatement;
import edu.bank.domain.model.AccountId;

public interface GenerateMonthlyStatementQuery {
    MonthlyStatement generate(AccountId accountId);
}