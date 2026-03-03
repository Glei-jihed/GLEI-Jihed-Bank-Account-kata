package edu.bank.domain.model.testsupport;

import edu.bank.domain.model.Account;
import edu.bank.domain.model.AccountId;

public final class AccountFixture {

    private AccountFixture() {
    }

    public static Account aCurrentAccount() {
        return Account.openCurrent(AccountId.of("ACC-1"));
    }

    public static Account aCurrentAccount(String id) {
        return Account.openCurrent(AccountId.of(id));
    }
}
