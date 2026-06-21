package br.com.zenon;

import java.math.BigDecimal;
import java.util.Objects;

public record TransactionCostumer(String name, BigDecimal oldBalance, BigDecimal newBalance) {

    public TransactionCostumer {
        Objects.requireNonNull(name);
        Objects.requireNonNull(oldBalance);
        Objects.requireNonNull(newBalance);

        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }

        if(newBalance.signum() < 0) {
            throw new IllegalArgumentException("newBalance value should be positive or zero: " + newBalance);
        }

        if(oldBalance.signum() < 0) {
            throw new IllegalArgumentException("oldBalance value should be positive or zero: " + oldBalance);
        }
    }

}
