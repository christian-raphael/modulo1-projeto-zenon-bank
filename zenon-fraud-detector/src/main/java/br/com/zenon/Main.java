package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    static void main() {
        Transaction transaction1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
                new TransactionCostumer("C1231006715", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCostumer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false, false);

        Transaction transaction2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCostumer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCostumer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false);

        IO.println(transaction1);
        IO.println(transaction2);

        IO.println("------------");

        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactionList = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        transactionList.stream().limit(10).forEach(IO::println);

        IO.println("------------");

        List<Transaction> transactionBadData = transactionIngestor.read("data/paysim_with_bad_data.csv");
        IO.println(transactionBadData.size());
        transactionBadData.forEach(IO::println);
    }

}
