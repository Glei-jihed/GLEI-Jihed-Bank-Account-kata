package edu.bank.adapters.persistence.mapper;

import edu.bank.adapters.persistence.entity.OperationEntity;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Money;
import edu.bank.domain.model.Operation;

import java.math.BigDecimal;
import java.util.Objects;

public class OperationEntityMapper {

    public Operation toDomain(OperationEntity entity) {
        return new Operation(
                entity.getOccurredAt(),
                entity.getType(),
                Money.of(entity.getAmount().toPlainString())
        );
    }

    public OperationEntity toEntity(AccountId accountId, Operation operation) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(operation, "operation must not be null");

        BigDecimal amount = operation.amount().amount();

        return new OperationEntity(
                accountId.value(),
                operation.occurredAt(),
                operation.type(),
                amount
        );
    }
}