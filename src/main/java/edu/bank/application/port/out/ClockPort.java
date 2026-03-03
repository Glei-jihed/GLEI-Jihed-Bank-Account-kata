package edu.bank.application.port.out;

import java.time.Instant;

@FunctionalInterface
public interface ClockPort {
    Instant now();
}