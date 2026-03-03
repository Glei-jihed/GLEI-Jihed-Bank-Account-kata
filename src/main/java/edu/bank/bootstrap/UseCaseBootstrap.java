package edu.bank.bootstrap;

import edu.bank.adapters.persistence.adapter.AccountRepositoryAdapter;
import edu.bank.adapters.persistence.mapper.AccountEntityMapper;
import edu.bank.adapters.persistence.repository.AccountJpaRepository;
import edu.bank.application.port.out.ClockPort;
import edu.bank.application.port.out.LoadAccountPort;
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
}