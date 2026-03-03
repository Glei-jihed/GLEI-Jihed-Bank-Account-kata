package edu.bank.application.port.out;

import edu.bank.domain.model.Account;

public interface SaveAccountPort {
    void save(Account account);
}