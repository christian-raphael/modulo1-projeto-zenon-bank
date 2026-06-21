package br.com.zenon;

import java.math.BigDecimal;
import java.util.Objects;

public record Transaction(int step, TransactionType type, BigDecimal amount, TransactionCostumer origin,
                          TransactionCostumer recipient, boolean isFraud, boolean isFlaggedFraud) {

    public Transaction {
        Objects.requireNonNull(type);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(origin);
        Objects.requireNonNull(recipient);

        if(step < 1) {
            throw new IllegalArgumentException("Step should be positive: " + step);
        }

        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount should be positive or zero: "  + amount);
        }
    }
}
