package edu.bank.adapters.persistence.mapper;

import edu.bank.adapters.persistence.entity.AccountEntity;
import edu.bank.domain.model.*;
import edu.bank.domain.model.enums.AccountType;

import java.math.BigDecimal;
import java.util.Objects;

public class AccountEntityMapper {

    public Account toDomain(AccountEntity entity) {
        Objects.requireNonNull(entity, "entity must not be null");

        AccountId accountId = AccountId.of(entity.getAccountId());
        AccountType type = entity.getType();

        Account account = switch (type) {
            case CURRENT -> {
                BigDecimal overdraft = entity.getOverdraftLimit();
                if (overdraft != null && overdraft.compareTo(BigDecimal.ZERO) > 0) {
                    yield Account.openCurrentWithOverdraft(accountId, Money.of(overdraft.toPlainString()));
                }
                yield Account.openCurrent(accountId);
            }
            case SAVINGS -> {
                BigDecimal ceiling = entity.getDepositCeiling();
                if (ceiling == null) {
                    throw new IllegalStateException("Savings account must have a deposit ceiling");
                }
                yield Account.openSavings(accountId, Money.of(ceiling.toPlainString()));
            }
        };

        BigDecimal bal = entity.getBalance();
        if (bal != null && bal.compareTo(BigDecimal.ZERO) > 0) {
            account.deposit(Money.of(bal.toPlainString()));
        }

        return account;
    }
}