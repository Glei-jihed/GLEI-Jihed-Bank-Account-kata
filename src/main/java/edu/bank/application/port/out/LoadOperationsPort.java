package edu.bank.application.port.out;

import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Operation;

import java.time.Instant;
import java.util.List;

public interface LoadOperationsPort {
    List<Operation> loadForAccountBetween(AccountId accountId, Instant fromInclusive, Instant toInclusive);
}