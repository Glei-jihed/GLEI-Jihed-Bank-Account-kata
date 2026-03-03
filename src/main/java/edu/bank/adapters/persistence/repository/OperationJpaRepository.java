package edu.bank.adapters.persistence.repository;

import edu.bank.adapters.persistence.entity.OperationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface OperationJpaRepository extends JpaRepository<OperationEntity, Long> {

    List<OperationEntity> findByAccountIdAndOccurredAtBetween(
            String accountId,
            Instant fromInclusive,
            Instant toInclusive
    );
}