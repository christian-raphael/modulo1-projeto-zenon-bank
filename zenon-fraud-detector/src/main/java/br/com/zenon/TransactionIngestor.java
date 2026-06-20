package br.com.zenon;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TransactionIngestor {

    public List<Transaction> read(String filename) {
      Path path = Path.of(filename);
      try {
          List<String> lines = Files.readAllLines(path);
          return  lines.stream()
                  .skip(1)
                  .limit(1000)
                  .map(this::parseTransaction)
                  .toList();
      } catch (Exception e) {
        throw new RuntimeException("Erro ao ler o arquivo: " + filename, e);
      }
    }

    private Transaction parseTransaction(String data) {
        String[] chunk = data.split(",");

        int step = Integer.parseInt(chunk[0]);
        TransactionType type = TransactionType.valueOf(chunk[1]);
        BigDecimal amount = new BigDecimal(chunk[2]);

        TransactionCostumer origin = new TransactionCostumer(chunk[3], new BigDecimal(chunk[4]), new BigDecimal(chunk[5]));
        TransactionCostumer recipient = new TransactionCostumer(chunk[6], new BigDecimal(chunk[7]), new BigDecimal(chunk[8]));

        boolean isFraud = "1".equals(chunk[9]);
        boolean isFlaggedFraud = "1".equals(chunk[10]);

        return new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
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

                Transaction transaction = parseTransaction(data);
                transactions.add(transaction);
            }

            return transactions;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + filename, e);
        }
    }
}
