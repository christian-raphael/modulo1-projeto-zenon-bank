package br.com.zenon;

public class IngestionMain {

    void main() {

        var transactionIngestor = new EfficientTransactionIngestor();

        TransactionSQLRepository transactionSQLRepository = new TransactionSQLRepository();

        long startTimeList = System.nanoTime();

        transactionIngestor.readAsBatch("data/PS_20174392719_1491204439457_log.csv", transactionSQLRepository::saveAll);

        var endTimeList = System.nanoTime();

        System.out.println((endTimeList - startTimeList) / 1_000_000 + "ms");

    }

}
