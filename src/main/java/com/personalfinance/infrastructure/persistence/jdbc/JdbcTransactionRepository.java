package com.personalfinance.infrastructure.persistence.jdbc;

import com.personalfinance.domain.model.Transaction;
import com.personalfinance.domain.repository.TransactionRepository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransactionRepository implements TransactionRepository {
    private final DataSource dataSource;

    public JdbcTransactionRepository(DataSource dataSource)
    {
        this.dataSource = dataSource;
    }
    public void save(Transaction transaction) {
        String sql = """
                INSERT INTO transactions
                (amount, description, transaction_date, category_id)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, transaction.getAmount());
            statement.setString(2, transaction.getDescription());
            statement.setDate(3, Date.valueOf(transaction.getTransactionDate()));
            statement.setInt(4, transaction.getCategoryId());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction.", e);
        }
    }

    @Override
    public List<Transaction> findAll() {
        String sql = "SELECT * FROM transactions ORDER BY id";

        List<Transaction> transactions = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                transactions.add(mapResultSetToTransaction(resultSet));
            }

            return transactions;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve transactions.", e);
        }
    }

    @Override
    public List<Transaction> findByCategory(int categoryId) {
        String sql = "SELECT * FROM transactions WHERE category_id = ?";

        List<Transaction> transactions = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, categoryId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(mapResultSetToTransaction(resultSet));
                }
            }

            return transactions;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve transactions by category.", e);
        }
    }

    @Override
    public Transaction findById(int id) {
        String sql = "SELECT * FROM transactions WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToTransaction(resultSet);
                }

                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve transaction.", e);
        }
    }

    @Override
    public void update(Transaction transaction) {
        String sql = """
                UPDATE transactions
                SET amount = ?,
                    description = ?,
                    transaction_date = ?,
                    category_id = ?
                WHERE id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, transaction.getAmount());
            statement.setString(2, transaction.getDescription());
            statement.setDate(3, Date.valueOf(transaction.getTransactionDate()));
            statement.setInt(4, transaction.getCategoryId());
            statement.setInt(5, transaction.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update transaction.", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete transaction.", e);
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet resultSet)
            throws SQLException {

        return new Transaction(
                resultSet.getInt("id"),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("description"),
                resultSet.getDate("transaction_date").toLocalDate(),
                resultSet.getInt("category_id"),
                resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}
