package br.com.zenon;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class TransactionIngestor {

    public static final int FRAUD_LIMIT = 100_000;

    public List<Transaction> read(String filename) {
      Path path = Path.of(filename);
      try {
          List<String> lines = Files.readAllLines(path);
          return  lines.stream()
                  .skip(1)
                  .limit(FRAUD_LIMIT)
                  .map(this::parseTransaction)
                  .filter(Optional::isPresent)
                  .map(Optional::get)
                  .toList();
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

    // Just for educational purposes

    public List<Transaction> readOldSchool(String filename) {
        List<Transaction> transactions = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filename);
            Scanner scanner = new Scanner(fis)) {

            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String data = scanner.nextLine();
                lineCount++;

                if(lineCount == 1) {
                    continue;
                }

                if (lineCount > 1001) {
                    break;
                }

                Optional<Transaction> transaction = parseTransaction(data);
                transaction.ifPresent(transactions::add);
            }

            return transactions;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + filename, e);
        }
    }
}
