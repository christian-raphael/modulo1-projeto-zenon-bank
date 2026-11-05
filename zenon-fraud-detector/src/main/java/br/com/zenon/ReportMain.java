package br.com.zenon;

import br.com.zenon.TransactionReport.Statistics;

public class ReportMain {

    static void main() {
        var report = new TransactionReport();

        Statistics statistics = report.generateReport("data/PS_20174392719_1491204439457_log.csv");

        IO.println("""
                    Total de linhas: %d
                    Total de fraudes: %d
                    Valor total transacionado: %.2f
                """.formatted(statistics.totalTransactions(), statistics.totalFrauds(), statistics.totalAmount()));
    }

}
