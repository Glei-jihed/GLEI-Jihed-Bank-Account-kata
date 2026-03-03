package edu.bank.adapters.persistence.adapter;

import edu.bank.adapters.persistence.mapper.OperationEntityMapper;
import edu.bank.adapters.persistence.repository.OperationJpaRepository;
import edu.bank.application.port.out.LoadOperationsPort;
import edu.bank.domain.model.AccountId;
import edu.bank.domain.model.Operation;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class OperationRepositoryAdapter implements LoadOperationsPort {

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
        throw new UnsupportedOperationException("Not implemented yet");
    }
}