package edu.bank.adapters.persistence.adapter;

import edu.bank.adapters.persistence.mapper.AccountEntityMapper;
import edu.bank.adapters.persistence.repository.AccountJpaRepository;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.SaveAccountPort;
import edu.bank.domain.model.Account;
import edu.bank.domain.model.AccountId;

import java.util.Objects;

public class AccountRepositoryAdapter implements LoadAccountPort, SaveAccountPort {

    private final AccountJpaRepository repository;
    private final AccountEntityMapper mapper;

    public AccountRepositoryAdapter(AccountJpaRepository repository, AccountEntityMapper mapper) {
        this.repository = Objects.requireNonNull(repository);
        this.mapper = Objects.requireNonNull(mapper);
    }

    @Override
    public Account load(AccountId accountId) {
        Objects.requireNonNull(accountId, "accountId must not be null");

        return repository.findById(accountId.value())
                .map(mapper::toDomain)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId.value()));
    }

    @Override
    public void save(Account account) {
        Objects.requireNonNull(account, "account must not be null");
        repository.save(mapper.toEntity(account));
    }
}