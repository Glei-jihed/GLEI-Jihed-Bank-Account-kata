package edu.bank.adapters.persistence.adapter;

import edu.bank.adapters.persistence.mapper.AccountEntityMapper;
import edu.bank.adapters.persistence.repository.AccountJpaRepository;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.domain.model.Account;
import edu.bank.domain.model.AccountId;

import java.util.Objects;

public class AccountRepositoryAdapter implements LoadAccountPort {

    private final AccountJpaRepository repository;
    private final AccountEntityMapper mapper;

    public AccountRepositoryAdapter(AccountJpaRepository repository, AccountEntityMapper mapper) {
        this.repository = Objects.requireNonNull(repository);
        this.mapper = Objects.requireNonNull(mapper);
    }

    @Override
    public Account load(AccountId accountId) {
        // TODO : add the logic to find the account byId
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
