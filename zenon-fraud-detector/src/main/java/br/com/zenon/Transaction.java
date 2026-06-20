package br.com.zenon;

import java.math.BigDecimal;

public record Transaction(Integer step, TransactionType type, Double amount, String nameOrig, Double oldBalanceOrg,
                          Double newBalanceOrig, String nameDest, Double oldBalanceDest, Double newBalanceDest,
                          int isFraud, int isFlaggedFraud) {
}
