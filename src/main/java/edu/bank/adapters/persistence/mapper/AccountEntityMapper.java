package edu.bank.adapters.persistence.mapper;

import edu.bank.adapters.persistence.entity.AccountEntity;
import edu.bank.domain.model.Account;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;

import java.math.BigDecimal;
import java.util.Objects;

public class AccountEntityMapper {

    public Account toDomain(AccountEntity entity) {
        Objects.requireNonNull(entity, "entity must not be null");

        Money balance = Money.of(entity.getBalance().toPlainString());

        Money overdraft = entity.getOverdraftLimit() == null
                ? null
                : Money.of(entity.getOverdraftLimit().toPlainString());

        Money ceiling = entity.getDepositCeiling() == null
                ? null
                : Money.of(entity.getDepositCeiling().toPlainString());

        return Account.rehydrate(
                AccountId.of(entity.getAccountId()),
                entity.getType(),
                balance,
                overdraft,
                ceiling
        );
    }

    public AccountEntity toEntity(Account account) {
        Objects.requireNonNull(account, "account must not be null");

        BigDecimal overdraft = account.overdraftLimitOrNull();
        BigDecimal ceiling = account.depositCeilingOrNull();

        return new AccountEntity(
                account.idValue(),
                account.type(),
                account.balance().amount(),
                overdraft,
                ceiling
        );
    }
}