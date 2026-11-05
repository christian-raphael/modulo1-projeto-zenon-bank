package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {

    static void main() {
//        Transaction transaction1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"),
//                new TransactionCostumer("C1231006715", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
//                new TransactionCostumer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
//                false, false);
//
//        Transaction transaction2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"),
//                new TransactionCostumer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0")),
//                new TransactionCostumer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
//                true, false);
//
//        IO.println(transaction1);
//        IO.println(transaction2);
//
//        IO.println("------------");
//
        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactionList = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
//        transactionList.stream().limit(10).forEach(IO::println);
//
//        IO.println("------------");
//
//        List<Transaction> transactionBadData = transactionIngestor.read("data/paysim_with_bad_data.csv");
//        IO.println(transactionBadData.size());
//        transactionBadData.forEach(IO::println);
//
//        IO.println("------------");
//
//        FraudAnalyzer fraudAnalyzer = new FraudAnalyzer(transactionList);
//
//        long fraudCount = fraudAnalyzer.countFrauds();
//        IO.println("1. Total de Fraudes: " + fraudCount);
//
//        List<BigDecimal> highestFraudsAmounts = fraudAnalyzer.findHighestValueFraudsAmounts(3);
//        IO.println("2. Top 3 Fraudes de Maior Valor: ");
//        highestFraudsAmounts.forEach(amount -> IO.println("- %.2f ".formatted(amount)));
//
//        List<String> suspiciousClients = fraudAnalyzer.findTopSuspiciousClients(5);
//        IO.println("3. Clientes Suspeitos: ");
//        suspiciousClients.forEach(IO::println);
//
//        BigDecimal totalFraudLoss = fraudAnalyzer.calculateTotalFraudLoss();
//        IO.println("4. Prejuizo Total: " + totalFraudLoss);
//
//        Map<TransactionType, Long> fraudsByTap = fraudAnalyzer.countFraudsByType();
//        IO.println("5. Fraudes por Tipo: ");
//        fraudsByTap.forEach((type, count) -> IO.println("- %s: %d".formatted(type, count)));
//

        String originName = "C1868032458";

        long startTimeList = System.nanoTime();

        TransactionRepository transactionListRepository = new TransactionListRepository(transactionList);

        transactionListRepository
                .findTransactionByOriginName(originName)
                .ifPresent(IO::println);

        var endTimeList = System.nanoTime();

        System.out.println((endTimeList - startTimeList) / 1_000_000 + "ms");

//        long startTimeMap = System.nanoTime();
//
//        TransactionRepository transactionMapRepository = new TransactionMapRepository(transactionList);
//
//        transactionMapRepository
//                .findTransactionByOriginName(originName);
//
//        var endTimeMap = System.nanoTime();
//
//        System.out.println((endTimeMap - startTimeMap) / 1_000_000 + "ms");
    }

}
