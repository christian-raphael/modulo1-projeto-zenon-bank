package br.com.zenon;

import java.util.List;

public class DBMain {

    void main() {

        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactionList = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");

        TransactionRepository transactionSQLRepository = new TransactionSQLRepository();

        transactionList.forEach(transactionSQLRepository::save);

        String originName = "C1231006815";

        long startTimeList = System.nanoTime();

        transactionSQLRepository
                .findTransactionByOriginName(originName)
                .ifPresent(IO::println);

        var endTimeList = System.nanoTime();

        System.out.println((endTimeList - startTimeList) / 1_000_000 + "ms");

    }

}
