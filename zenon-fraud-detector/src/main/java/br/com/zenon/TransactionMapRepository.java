package br.com.zenon;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository {

    private final Map<String, Transaction> transactionsByOriginName;

    public TransactionMapRepository(List<Transaction> transactionsByOriginName) {
        Objects.requireNonNull(transactionsByOriginName);
        this.transactionsByOriginName = transactionsByOriginName
                .stream()
                .collect(
                    Collectors.toMap(
                            transaction -> transaction.origin().name(),
                            Function.identity())
                    );
    }

    public Optional<Transaction> findTransactionByOriginName(String originName) {
        return Optional.ofNullable(transactionsByOriginName.get(originName));
    }

    public void save(Transaction transaction) {
        this.transactionsByOriginName.putIfAbsent(transaction.origin().name(), transaction);
    }

}
