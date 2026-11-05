package br.com.zenon;


import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {

    private record ReportTransaction(BigDecimal amount, boolean isFraud) {

    }

    public record Statistics(long totalTransactions, long totalFrauds, BigDecimal totalAmount) {
        private static final Statistics ZERO = new Statistics(0, 0, BigDecimal.ZERO);

        private Statistics addReportTransaction(ReportTransaction rt) {
            return new Statistics(totalTransactions + 1,
                    totalFrauds + (rt.isFraud ? 1 : 0),
                    totalAmount.add(rt.amount));
        }

        private Statistics add(Statistics other) {
            return new Statistics(totalTransactions + other.totalTransactions,
                    totalFrauds + other.totalFrauds,
                    totalAmount.add(other.totalAmount));
        }
    }

    public Statistics generateReport(String filename) {
        Path path = Paths.get(filename);
        try (Stream<String> lines = Files.lines(path)) {
            return lines
                    .skip(1)
                    .map(this::parseReportTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(Statistics.ZERO, Statistics::addReportTransaction, Statistics::add);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + filename, e);
        }
    }

    private Optional<ReportTransaction> parseReportTransaction(String data) {
        try {
            String[] chunk = data.split(",");

            this.validateValue(chunk[2], "Amount");
            BigDecimal amount = new BigDecimal(chunk[2]);

            boolean isFraud = "1".equals(chunk[9]);

            return Optional.of(new ReportTransaction(amount, isFraud));
        } catch (Exception e) {
            System.err.println("Erro: " + data + " | " + e.getMessage());
            return Optional.empty();
        }
    }

    private void validateValue(String value, String fieldName) {
        if(value == null || value.trim().isBlank()) throw new IllegalArgumentException(fieldName + " cannot be null or blank");
    }

}
