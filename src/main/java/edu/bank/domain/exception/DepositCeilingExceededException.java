package edu.bank.domain.exception;

public class DepositCeilingExceededException extends RuntimeException {
    public DepositCeilingExceededException() {
        super("Deposit ceiling exceeded");
    }
}
