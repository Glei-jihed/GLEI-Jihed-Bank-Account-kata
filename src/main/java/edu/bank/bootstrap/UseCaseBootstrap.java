package edu.bank.bootstrap;

import edu.bank.adapters.persistence.adapter.AccountRepositoryAdapter;
import edu.bank.adapters.persistence.adapter.OperationRepositoryAdapter;
import edu.bank.adapters.persistence.mapper.AccountEntityMapper;
import edu.bank.adapters.persistence.mapper.OperationEntityMapper;
import edu.bank.adapters.persistence.repository.AccountJpaRepository;
import edu.bank.adapters.persistence.repository.OperationJpaRepository;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
import edu.bank.application.port.out.LoadOperationsPort;
import edu.bank.application.usecase.GenerateMonthlyStatementService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;

@Configuration
public class UseCaseBootstrap {

    @Bean
    public ClockPort clockPort() {
        return Instant::now;
    }

    @Bean
    public LoadAccountPort loadAccountPort(AccountJpaRepository repository) {
        return new AccountRepositoryAdapter(repository, new AccountEntityMapper());
    }

    @Bean
    public LoadOperationsPort loadOperationsPort(OperationJpaRepository repository) {
        return new OperationRepositoryAdapter(repository, new OperationEntityMapper());
    }

    @Bean
    public GenerateMonthlyStatementQuery generateMonthlyStatementQuery(
            LoadAccountPort loadAccountPort,
            LoadOperationsPort loadOperationsPort,
            ClockPort clockPort
    ) {
        return new GenerateMonthlyStatementService(
                loadAccountPort,
                loadOperationsPort,
                clockPort
        );
    }
}