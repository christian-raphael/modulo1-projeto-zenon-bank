package br.com.zenon;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository {

    private static final int JDBC_BATCH_SIZE = 1_000;

    public Optional<Transaction> findTransactionByOriginName(String originName) {
        String sql = """
                    SELECT 
                        step, 
                        type, 
                        amount, 
                        name_orig, 
                        old_balance_orig,
                        new_balance_orig, 
                        name_dest, 
                        old_balance_dest, 
                        new_balance_dest, 
                        is_fraud, 
                        is_flagged_fraud
                    FROM transactions
                    WHERE name_orig = ?
                    LIMIT 1
                    """;

        try (Connection connection = ConnectionFactory.getConnection()) {
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setString(1, originName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    var transaction = mapResultSetToTransaction(resultSet);
                    return Optional.of(transaction);
                } else {
                    IO.println("Transação não encontrada para a Origin: " + originName);
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void save(Transaction transaction) {
        String sql = """
                    INSERT INTO transactions (step, `type`, amount, name_orig, old_balance_orig, new_balance_orig, name_dest,
                                                 old_balance_dest, new_balance_dest, is_fraud, is_flagged_fraud)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection()) {
            PreparedStatement statement = connection.prepareStatement(sql);

            statement.setInt(1, transaction.step());
            statement.setString(2, transaction.type().name());
            statement.setBigDecimal(3, transaction.amount());
            statement.setString(4, transaction.origin().name());
            statement.setBigDecimal(5, transaction.origin().oldBalance());
            statement.setBigDecimal(6, transaction.origin().newBalance());
            statement.setString(7, transaction.recipient().name());
            statement.setBigDecimal(8, transaction.recipient().oldBalance());
            statement.setBigDecimal(9, transaction.recipient().newBalance());
            statement.setBoolean(10, transaction.isFraud());
            statement.setBoolean(11, transaction.isFlaggedFraud());

            statement.execute();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar nova transação" + e);
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet resultSet) {
        try {
            int step = resultSet.getInt("step");
            TransactionType type = TransactionType.valueOf(resultSet.getString("type"));
            BigDecimal amount = resultSet.getBigDecimal("amount");

            TransactionCostumer origin = new TransactionCostumer(
                    resultSet.getString("name_orig"),
                    resultSet.getBigDecimal("old_balance_orig"),
                    resultSet.getBigDecimal("new_balance_orig")
            );

            TransactionCostumer recipient = new TransactionCostumer(
                    resultSet.getString("name_dest"),
                    resultSet.getBigDecimal("old_balance_dest"),
                    resultSet.getBigDecimal("new_balance_dest")
            );

            boolean isFraud = resultSet.getBoolean("is_fraud");
            boolean isFlaggedFraud = resultSet.getBoolean("is_flagged_fraud");

            return new Transaction(step, type, amount, origin, recipient, isFraud, isFlaggedFraud);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveAll(List<Transaction> transactions) {
        String sql = """
                    INSERT INTO transactions (step, `type`, amount, name_orig, old_balance_orig, new_balance_orig, name_dest,
                                                 old_balance_dest, new_balance_dest, is_fraud, is_flagged_fraud)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = ConnectionFactory.getConnection()) {
            connection.setAutoCommit(false);

            int count = 0;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for(Transaction transaction : transactions) {
                    statement.setInt(1, transaction.step());
                    statement.setString(2, transaction.type().name());
                    statement.setBigDecimal(3, transaction.amount());
                    statement.setString(4, transaction.origin().name());
                    statement.setBigDecimal(5, transaction.origin().oldBalance());
                    statement.setBigDecimal(6, transaction.origin().newBalance());
                    statement.setString(7, transaction.recipient().name());
                    statement.setBigDecimal(8, transaction.recipient().oldBalance());
                    statement.setBigDecimal(9, transaction.recipient().newBalance());
                    statement.setBoolean(10, transaction.isFraud());
                    statement.setBoolean(11, transaction.isFlaggedFraud());

                    statement.addBatch();
                    count++;

                    if(count % JDBC_BATCH_SIZE == 0) {
                        IO.println("Executando batch JDBC");
                        statement.executeBatch();
                        connection.commit();
                    }
                }

                IO.println("Executando batch final JDBC");
                statement.executeBatch();
                connection.commit();
                connection.setAutoCommit(true);

            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException("Erro ao executar rollback: " + e);
                }
                throw new RuntimeException("Erro ao salvar nova transação: " + e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro na conexão: " + e);
        }


    }

}
