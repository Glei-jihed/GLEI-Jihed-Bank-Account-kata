package edu.bank.application.port.out;

import edu.bank.domain.model.Account;
import edu.bank.domain.model.AccountId;

public interface LoadAccountPort {
    Account load(AccountId accountId);
}