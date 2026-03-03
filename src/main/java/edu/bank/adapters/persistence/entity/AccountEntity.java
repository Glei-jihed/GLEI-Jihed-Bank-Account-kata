package edu.bank.adapters.persistence.entity;

import edu.bank.domain.model.enums.AccountType;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    @Column(name = "account_id", nullable = false, updatable = false)
    private String accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private AccountType type;

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(name = "overdraft_limit", precision = 19, scale = 2)
    private BigDecimal overdraftLimit;

    @Column(name = "deposit_ceiling", precision = 19, scale = 2)
    private BigDecimal depositCeiling;

    protected AccountEntity() {
    }

    public AccountEntity(String accountId,
                         AccountType type,
                         BigDecimal balance,
                         BigDecimal overdraftLimit,
                         BigDecimal depositCeiling) {
        this.accountId = accountId;
        this.type = type;
        this.balance = balance;
        this.overdraftLimit = overdraftLimit;
        this.depositCeiling = depositCeiling;
    }

    public String getAccountId() { return accountId; }
    public AccountType getType() { return type; }
    public BigDecimal getBalance() { return balance; }
    public BigDecimal getOverdraftLimit() { return overdraftLimit; }
    public BigDecimal getDepositCeiling() { return depositCeiling; }
}