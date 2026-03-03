package edu.bank.domain.exception;

public class OverdraftLimitExceededException extends RuntimeException {
    public OverdraftLimitExceededException() {
        super("Overdraft limit exceeded");
    }
}
