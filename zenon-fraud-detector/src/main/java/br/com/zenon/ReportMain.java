package br.com.zenon;

import br.com.zenon.TransactionReport.Statistics;

import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {

    void main(String[] args) {
        String language = (args.length > 0) ? args[0] : "pt";
        var locale = Locale.of(language);

        var integerFormatter = NumberFormat.getIntegerInstance(locale);
        var currencyFormatter = NumberFormat.getCurrencyInstance(locale);
        currencyFormatter.setCurrency(Currency.getInstance("USD"));

        ResourceBundle reportBundle = ResourceBundle.getBundle("report", locale);

        var report = new TransactionReport();

        Statistics statistics = report.generateReport("data/PS_20174392719_1491204439457_log.csv");

        String formattedTotalTransactions = integerFormatter.format(statistics.totalTransactions());
        String formattedTotalFrauds = integerFormatter.format(statistics.totalFrauds());
        String formattedTotalAmount = currencyFormatter.format(statistics.totalAmount());

        String msgTotalTransactions = reportBundle.getString("label.total.transactions");
        String msgTotalFrauds = reportBundle.getString("label.total.frauds");
        String msgTotalAmount = reportBundle.getString("label.total.amount");

        IO.println("""
                    %s: %s
                    %s: %s
                    %s: %s
                """.formatted(
                        msgTotalTransactions, formattedTotalTransactions,
                        msgTotalFrauds, formattedTotalFrauds,
                        msgTotalAmount, formattedTotalAmount));
    }

}
