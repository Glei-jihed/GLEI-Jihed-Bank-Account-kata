package edu.bank.application.port.in;

import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;

public interface DepositMoneyUseCase {
    void deposit(AccountId accountId, Money amount);
}