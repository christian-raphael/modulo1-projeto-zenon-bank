package br.com.zenon;

import java.util.Optional;

public interface TransactionRepository {

    Optional<Transaction> findTransactionByOriginName(String originName);

    void save(Transaction transaction);

}
