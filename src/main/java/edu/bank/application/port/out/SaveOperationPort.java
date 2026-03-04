package edu.bank.application.port.out;

import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Operation;

public interface SaveOperationPort {
    void save(AccountId accountId, Operation operation);
}