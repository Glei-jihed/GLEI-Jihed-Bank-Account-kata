package edu.bank.bootstrap;

import edu.bank.adapters.persistence.adapter.AccountRepositoryAdapter;
import edu.bank.adapters.persistence.adapter.OperationRepositoryAdapter;
import edu.bank.adapters.persistence.mapper.AccountEntityMapper;
import edu.bank.adapters.persistence.mapper.OperationEntityMapper;
import edu.bank.adapters.persistence.repository.AccountJpaRepository;
import edu.bank.adapters.persistence.repository.OperationJpaRepository;
import edu.bank.application.port.in.DepositMoneyUseCase;
import edu.bank.application.port.in.GenerateMonthlyStatementQuery;
import edu.bank.application.port.in.WithdrawMoneyUseCase;
import edu.bank.application.port.out.*;
import edu.bank.application.usecase.DepositMoneyService;
import edu.bank.application.usecase.GenerateMonthlyStatementService;
import edu.bank.application.usecase.WithdrawMoneyService;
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
    public SaveAccountPort saveAccountPort(AccountJpaRepository repository) {
        return new AccountRepositoryAdapter(repository, new AccountEntityMapper());
    }

    @Bean
    public LoadOperationsPort loadOperationsPort(OperationJpaRepository repository) {
        return new OperationRepositoryAdapter(repository, new OperationEntityMapper());
    }

    @Bean
    public SaveOperationPort saveOperationPort(OperationJpaRepository repository) {
        return new OperationRepositoryAdapter(repository, new OperationEntityMapper());
    }

    @Bean
    public GenerateMonthlyStatementQuery generateMonthlyStatementQuery(
            LoadAccountPort loadAccountPort,
            LoadOperationsPort loadOperationsPort,
            ClockPort clockPort
    ) {
        return new GenerateMonthlyStatementService(loadAccountPort, loadOperationsPort, clockPort);
    }

    @Bean
    public DepositMoneyUseCase depositMoneyUseCase(
            LoadAccountPort loadAccountPort,
            SaveAccountPort saveAccountPort,
            SaveOperationPort saveOperationPort,
            ClockPort clockPort
    ) {
        return new DepositMoneyService(loadAccountPort, saveAccountPort, saveOperationPort, clockPort);
    }

    @Bean
    public WithdrawMoneyUseCase withdrawMoneyUseCase(
            LoadAccountPort loadAccountPort,
            SaveAccountPort saveAccountPort,
            SaveOperationPort saveOperationPort,
            ClockPort clockPort
    ) {
        return new WithdrawMoneyService(loadAccountPort, saveAccountPort, saveOperationPort, clockPort);
    }
}