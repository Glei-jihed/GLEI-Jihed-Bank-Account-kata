package edu.bank.adapters.persistence.adapter;

import edu.bank.adapters.persistence.mapper.OperationEntityMapper;
import edu.bank.adapters.persistence.repository.OperationJpaRepository;
import edu.bank.application.port.out.LoadOperationsPort;
import edu.bank.application.port.out.SaveOperationPort;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Operation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class OperationRepositoryAdapter implements LoadOperationsPort, SaveOperationPort {

    private final OperationJpaRepository repository;
    private final OperationEntityMapper mapper;

    public OperationRepositoryAdapter(OperationJpaRepository repository,
                                      OperationEntityMapper mapper) {
        this.repository = Objects.requireNonNull(repository);
        this.mapper = Objects.requireNonNull(mapper);
    }

    @Override
    public List<Operation> loadForAccountBetween(
            AccountId accountId,
            Instant fromInclusive,
            Instant toInclusive
    ) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(fromInclusive, "fromInclusive must not be null");
        Objects.requireNonNull(toInclusive, "toInclusive must not be null");

        return repository
                .findByAccountIdAndOccurredAtBetween(
                        accountId.value(),
                        fromInclusive,
                        toInclusive
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void save(AccountId accountId, Operation operation) {
        Objects.requireNonNull(accountId, "accountId must not be null");
        Objects.requireNonNull(operation, "operation must not be null");

        repository.save(mapper.toEntity(accountId, operation));
    }
}