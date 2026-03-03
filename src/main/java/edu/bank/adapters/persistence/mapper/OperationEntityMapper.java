package edu.bank.adapters.persistence.mapper;

import edu.bank.adapters.persistence.entity.OperationEntity;
import edu.bank.domain.model.Money;
import edu.bank.domain.model.Operation;

public class OperationEntityMapper {

    public Operation toDomain(OperationEntity entity) {
        return new Operation(
                entity.getOccurredAt(),
                entity.getType(),
                Money.of(entity.getAmount().toPlainString())
        );
    }
}