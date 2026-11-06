package br.com.zenon;

import java.util.List;
import java.util.Optional;

public class TransactionListRepository implements TransactionRepository {

    private final List<Transaction> transactions;

    public TransactionListRepository(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public Optional<Transaction> findTransactionByOriginName(String originName) {
        return transactions.stream()
                .filter(transaction -> transaction.origin().name().equals(originName))
                .findFirst();
    }

    public void save(Transaction transaction) {
        transactions.add(transaction);
    }

}
