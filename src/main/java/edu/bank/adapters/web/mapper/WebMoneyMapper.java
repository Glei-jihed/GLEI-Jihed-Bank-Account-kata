package edu.bank.adapters.web.mapper;

import edu.bank.domain.model.Money;

import java.math.BigDecimal;
import java.util.Objects;

public class WebMoneyMapper {

    public Money toDomain(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount must not be null");
        return Money.of(amount.toPlainString());
    }

    public BigDecimal toApi(Money money) {
        Objects.requireNonNull(money, "money must not be null");
        return money.amount();
    }
}