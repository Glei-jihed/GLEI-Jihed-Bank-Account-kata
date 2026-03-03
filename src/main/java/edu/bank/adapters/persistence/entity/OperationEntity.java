package edu.bank.adapters.persistence.entity;

import edu.bank.domain.model.enums.OperationType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "operations")
public class OperationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private OperationType type;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    protected OperationEntity() {}

    public OperationEntity(String accountId,
                           Instant occurredAt,
                           OperationType type,
                           BigDecimal amount) {
        this.accountId = accountId;
        this.occurredAt = occurredAt;
        this.type = type;
        this.amount = amount;
    }

    public String getAccountId() { return accountId; }
    public Instant getOccurredAt() { return occurredAt; }
    public OperationType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
}