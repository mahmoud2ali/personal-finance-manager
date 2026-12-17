
package com.personalfinance.infrastructure.persistence.jdbc;

import com.personalfinance.domain.enums.CategoryType;
import com.personalfinance.domain.model.CategorySummary;
import com.personalfinance.domain.model.FinancialSummary;
import com.personalfinance.domain.repository.FinancialSummaryRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcFinancialSummaryRepository
        implements FinancialSummaryRepository {

    private final DataSource dataSource;

    public JdbcFinancialSummaryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private static final String FINANCIAL_SUMMARY_SQL = """
        SELECT
            COALESCE(SUM(
                CASE WHEN c.type = 'INCOME'
                THEN t.amount ELSE 0 END
            ), 0) AS total_income,

            COALESCE(SUM(
                CASE WHEN c.type = 'EXPENSE'
                THEN t.amount ELSE 0 END
            ), 0) AS total_expenses

        FROM transactions t
        INNER JOIN categories c
            ON c.id = t.category_id
        """;

    private static final String FINANCIAL_SUMMARY_BETWEEN_SQL =
            FINANCIAL_SUMMARY_SQL + """
                    WHERE transaction_date BETWEEN ? AND ?
                    """;

    private static final String CATEGORY_SUMMARY_SQL = """
            SELECT
                c.id AS category_id,
                c.name AS category_name,
                SUM(t.amount) AS total_amount

            FROM transactions t
            INNER JOIN categories c
                ON c.id = t.category_id

            WHERE c.type = ?

            GROUP BY c.id, c.name

            ORDER BY total_amount DESC
            """;

    public FinancialSummary getFinancialSummary() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FINANCIAL_SUMMARY_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            return mapFinancialSummary(resultSet);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve financial summary.", e
            );
        }
    }

    public FinancialSummary getFinancialSummaryBetween(
            LocalDate startDate,
            LocalDate endDate
    ) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FINANCIAL_SUMMARY_BETWEEN_SQL)) {

            statement.setObject(1, startDate);
            statement.setObject(2, endDate);

            try (ResultSet resultSet = statement.executeQuery()) {
                return mapFinancialSummary(resultSet);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve financial summary for date range.", e
            );
        }
    }


    public List<CategorySummary> getCategorySummaries(
            CategoryType type
    ) {
        List<CategorySummary> summaries = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(CATEGORY_SUMMARY_SQL)) {

            statement.setString(1, type.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    summaries.add(mapCategorySummary(resultSet));
                }
            }

            return summaries;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to retrieve category summaries.", e
            );
        }
    }

    private FinancialSummary mapFinancialSummary(ResultSet resultSet)
            throws SQLException {

        if (!resultSet.next()) {
            throw new SQLException("Financial summary query returned no result.");
        }

        var totalIncome = resultSet.getBigDecimal("total_income");
        var totalExpenses = resultSet.getBigDecimal("total_expenses");

        return new FinancialSummary(
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses)
        );
    }

    private CategorySummary mapCategorySummary(ResultSet resultSet)
            throws SQLException {

        return new CategorySummary(
                resultSet.getInt("category_id"),
                resultSet.getString("category_name"),
                resultSet.getBigDecimal("total_amount")
        );
    }
}
