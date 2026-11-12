package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int FRAUD_LIMIT = 10_000;
    public static final int LINE_BATCH_SIZE = 2_500;

    public void readAsBatch(String filename, Consumer<List<Transaction>> consumer) {
        Path path = Path.of(filename);
        try(ExecutorService executorService = Executors.newFixedThreadPool(10);
            Stream<String> lines = Files.lines(path).skip(1)) {
           var iterator = lines.iterator();

           List<String> lineBatch = new ArrayList<>(LINE_BATCH_SIZE);

           while (iterator.hasNext()) {
               String line = iterator.next();
               lineBatch.add(line);

               if(lineBatch.size() >= LINE_BATCH_SIZE) {
                   IO.println ("Executando batch INGESTOR...");
                   List<String> currentLineBatch = List.copyOf(lineBatch);
                   executorService.submit(() -> executeBatch(currentLineBatch, consumer));
                   lineBatch.clear();
               }
           }

           if(!lineBatch.isEmpty()) {
               IO.println ("Executando batch final INGESTOR");
               List<String> currentLineBatch = List.copyOf(lineBatch);
               executorService.submit(() -> executeBatch(currentLineBatch, consumer));
           }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + filename, e);
        }
    }

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> consumer) {
        List<Transaction> transactions = lineBatch.stream()
            .map(this::parseTransaction)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        consumer.accept(transactions);
    }

    public void readAsStream(String filename, Consumer<Transaction> consumer) {
        Path path = Path.of(filename);
        try(Stream<String> lines = Files.lines(path)) {
            lines
                .skip(1)
                .limit(FRAUD_LIMIT)
                .map(this::parseTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(consumer);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + filename, e);
        }
    }

    private Optional<Transaction> parseTransaction(String data) {
        try {
            String[] chunk = data.split(",");

            int step = Integer.parseInt(chunk[0]);
            TransactionType type = TransactionType.valueOf(chunk[1]);

            this.validateValue(chunk[2], "Amount");
            BigDecimal amount = new BigDecimal(chunk[2]);

            this.validateValue(chunk[4], "Origin newBalance");
            this.validateValue(chunk[5], "Origin oldBalance");
            TransactionCostumer origin = new TransactionCostumer(chunk[3], new BigDecimal(chunk[4]), new BigDecimal(chunk[5]));

            this.validateValue(chunk[7], "Recipient newBalance");
            this.validateValue(chunk[8], "Recipient oldBalance");
            TransactionCostumer recipient = new TransactionCostumer(chunk[6], new BigDecimal(chunk[7]), new BigDecimal(chunk[8]));

            boolean isFraud = "1".equals(chunk[9]);
            boolean isFlaggedFraud = "1".equals(chunk[10]);

            return Optional.of(new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud));
        } catch (Exception e) {
            System.err.println("Erro: " + data + " | " + e.getMessage());
            return Optional.empty();
        }
    }

    private void validateValue(String value, String fieldName) {
        if(value == null || value.trim().isBlank()) throw new IllegalArgumentException(fieldName + " cannot be null or blank");
    }

}
